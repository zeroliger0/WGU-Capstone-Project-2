package com.artspirationbyaqsa.service;

import com.artspirationbyaqsa.model.Cart;
import com.artspirationbyaqsa.model.Product;
import com.artspirationbyaqsa.repository.CartRepository;
import com.artspirationbyaqsa.repository.ProductRepository;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service for managing shopping carts
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CartService {

    private final CartRepository cartRepository;
    private final ProductRepository productRepository;

    private static final int CART_EXPIRATION_HOURS = 24;

    /**
     * Get existing cart for session (read-only, doesn't create new cart)
     */
    @Transactional(readOnly = true)
    public Cart getCart(HttpSession session) {
        String sessionId = session.getId();
        log.info("=== GET CART (READ-ONLY) ===");
        log.info("Session ID: {}", sessionId);

        List<Cart> activeCarts = cartRepository.findBySessionIdAndStatusOrderByCreatedAtDesc(
                sessionId, Cart.CartStatus.ACTIVE);

        log.info("Found {} active carts for session {}", activeCarts.size(), sessionId);

        if (activeCarts.isEmpty()) {
            log.info("No active cart found for session {}, returning empty cart", sessionId);
            Cart emptyCart = createEmptyCart(sessionId);
            return emptyCart;
        }

        // Log all found carts
        for (int i = 0; i < activeCarts.size(); i++) {
            Cart cart = activeCarts.get(i);
            log.info("Cart {}: ID={}, Items={}, Total=${}",
                    i, cart.getId(), cart.getTotalItems(), cart.getTotalAmount());
        }

        Cart cart = activeCarts.get(0);

        // If there are duplicates in read-only mode, just warn (don't clean up)
        if (activeCarts.size() > 1) {
            log.warn("DUPLICATE CARTS DETECTED in read-only mode! Found {} carts for session {}",
                    activeCarts.size(), sessionId);
        }

        // Validate cart state
        cart.isValid();

        log.info("Returning cart: ID={}, Items={}, Total=${}",
                cart.getId(), cart.getTotalItems(), cart.getTotalAmount());

        return cart;
    }

    /**
     * Get or create cart for session (creates new cart if none exists)
     * RACE CONDITION SAFE VERSION
     */
    @Transactional
    public Cart getOrCreateCart(HttpSession session) {
        String sessionId = session.getId();
        log.info("=== GET OR CREATE CART (RACE SAFE) ===");
        log.info("Session ID: {}", sessionId);

        // Try up to 3 times to handle race conditions
        for (int attempt = 1; attempt <= 3; attempt++) {
            try {
                List<Cart> activeCarts = cartRepository.findBySessionIdAndStatusOrderByCreatedAtDesc(
                        sessionId, Cart.CartStatus.ACTIVE);

                log.info("Attempt {}: Found {} active carts for session {}", attempt, activeCarts.size(), sessionId);

                if (!activeCarts.isEmpty()) {
                    Cart primaryCart = activeCarts.get(0);

                    // Clean up duplicates if any exist
                    if (activeCarts.size() > 1) {
                        log.warn("Found {} duplicate carts, cleaning up", activeCarts.size());
                        try {
                            primaryCart = cleanupDuplicateCartsImmediate(activeCarts);
                        } catch (Exception e) {
                            log.warn("Error during cleanup, continuing with primary cart: {}", e.getMessage());
                        }
                    }

                    // Extend expiration and save
                    primaryCart.extendExpiration(CART_EXPIRATION_HOURS);
                    primaryCart.isValid();

                    Cart savedCart = cartRepository.save(primaryCart);
                    log.info("Using existing cart: ID={}, Items={}", savedCart.getId(), savedCart.getTotalItems());
                    return savedCart;
                }

                // No existing cart - try to create new one
                Cart newCart = createNewCart(sessionId);
                try {
                    Cart savedCart = cartRepository.save(newCart);
                    log.info("Created new cart: ID={} for session {}", savedCart.getId(), sessionId);
                    return savedCart;
                } catch (Exception e) {
                    // Likely a race condition - another thread created a cart
                    log.warn("Failed to create cart on attempt {}: {}", attempt, e.getMessage());
                    if (attempt == 3) {
                        throw e; // Give up after 3 attempts
                    }
                    // Sleep briefly and retry
                    Thread.sleep(10 * attempt); // 10ms, 20ms, 30ms
                }
            } catch (Exception e) {
                log.error("Error in getOrCreateCart attempt {}: {}", attempt, e.getMessage());
                if (attempt == 3) {
                    throw new RuntimeException("Failed to get or create cart after 3 attempts", e);
                }
                try {
                    Thread.sleep(10 * attempt);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException("Interrupted while retrying cart creation", ie);
                }
            }
        }

        throw new RuntimeException("Failed to get or create cart");
    }

    /**
     * Add product to cart - RACE CONDITION SAFE VERSION with DB locking
     */
    @Transactional
    public Cart addToCart(HttpSession session, Long productId, int quantity) {
        for (int attempt = 1; attempt <= 3; attempt++) {
            try {
                log.info("=== ADD TO CART ATTEMPT {} ===", attempt);
                log.info("Session: {}, Product: {}, Quantity: {}", session.getId(), productId, quantity);

                if (quantity <= 0) {
                    throw new IllegalArgumentException("Quantity must be greater than 0");
                }

                // Get product
                Product product = productRepository.findById(productId)
                        .orElseThrow(() -> new IllegalArgumentException("Product not found with ID: " + productId));

                if (!Boolean.TRUE.equals(product.getIsAvailable())) {
                    throw new IllegalArgumentException("Product is not available: " + product.getTitle());
                }

                // Get or create cart
                Cart cart = getOrCreateCart(session);
                log.info("Using cart ID: {}", cart.getId());

                // CRITICAL: Reload cart with fresh data to avoid stale state
                cart = cartRepository.findById(cart.getId())
                        .orElseThrow(() -> new RuntimeException("Cart disappeared during operation"));

                // Force consolidation before adding
                cart.isValid();

                // Check existing quantity AFTER consolidation
                int existingQuantity = cart.getProductQuantity(productId);
                log.info("Product {} existing quantity after consolidation: {}", productId, existingQuantity);

                // Add item to cart
                cart.addItem(product, quantity);

                // Prepare and save cart
                cart.prepareForSave();
                Cart savedCart = cartRepository.save(cart);

                log.info("=== ADD TO CART SUCCESS ===");
                log.info("Final: Product {}, Quantity: {}, Total Items: {}, Total: ${}",
                        productId, savedCart.getProductQuantity(productId),
                        savedCart.getTotalItems(), savedCart.getTotalAmount());

                return savedCart;

            } catch (org.springframework.dao.OptimisticLockingFailureException |
                     org.springframework.dao.DataIntegrityViolationException e) {
                log.warn("Concurrency conflict on attempt {}: {}", attempt, e.getMessage());
                if (attempt == 3) {
                    throw new RuntimeException("Failed to add to cart due to concurrent access", e);
                }
                try {
                    Thread.sleep(50 * attempt); // 50ms, 100ms, 150ms
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException("Interrupted during retry", ie);
                }
            } catch (Exception e) {
                log.error("Error adding to cart on attempt {}: {}", attempt, e.getMessage(), e);
                if (attempt == 3) {
                    throw e;
                }
                try {
                    Thread.sleep(50 * attempt);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException("Interrupted during retry", ie);
                }
            }
        }

        throw new RuntimeException("Failed to add to cart after 3 attempts");
    }

    /**
     * Update item quantity in cart (sets absolute quantity)
     */
    @Transactional
    public Cart updateCartItemQuantity(HttpSession session, Long productId, int newQuantity) {
        log.debug("Updating product {} quantity to {} in cart for session {}",
                productId, newQuantity, session.getId());

        if (newQuantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative");
        }

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found with ID: " + productId));

        Cart cart = getOrCreateCart(session);

        if (newQuantity == 0) {
            cart.removeItem(product);
        } else {
            cart.setItemQuantity(product, newQuantity);
        }

        // Prepare cart for saving
        cart.prepareForSave();

        Cart savedCart = cartRepository.save(cart);

        log.info("Updated product {} quantity in cart for session {}: cart now has {} items",
                productId, session.getId(), savedCart.getTotalItems());

        return savedCart;
    }

    /**
     * Remove product from cart
     */
    @Transactional
    public Cart removeFromCart(HttpSession session, Long productId) {
        log.debug("Removing product {} from cart for session {}", productId, session.getId());

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found with ID: " + productId));

        Cart cart = getOrCreateCart(session);
        cart.removeItem(product);

        // Prepare cart for saving
        cart.prepareForSave();

        Cart savedCart = cartRepository.save(cart);

        log.info("Removed product {} from cart for session {}: cart now has {} items",
                productId, session.getId(), savedCart.getTotalItems());

        return savedCart;
    }

    /**
     * Clear all items from cart
     */
    @Transactional
    public Cart clearCart(HttpSession session) {
        log.debug("Clearing cart for session {}", session.getId());

        Cart cart = getOrCreateCart(session);
        cart.clearAllItems();

        // Prepare cart for saving
        cart.prepareForSave();

        Cart savedCart = cartRepository.save(cart);

        log.info("Cleared cart for session {}", session.getId());
        return savedCart;
    }

    /**
     * Get cart item count for session
     */
    @Transactional(readOnly = true)
    public int getCartItemCount(HttpSession session) {
        Cart cart = getCart(session);
        return cart.getTotalItems();
    }

    /**
     * Associate cart with customer email
     */
    @Transactional
    public Cart associateCartWithCustomer(HttpSession session, String customerEmail) {
        log.debug("Associating cart with customer email: {}", customerEmail);

        Cart cart = getOrCreateCart(session);
        cart.setCustomerEmail(customerEmail);

        Cart savedCart = cartRepository.save(cart);
        log.info("Associated cart {} with customer email: {}", savedCart.getId(), customerEmail);

        return savedCart;
    }

    /**
     * Mark cart as converted to order
     */
    @Transactional
    public void markCartAsConverted(Cart cart) {
        log.debug("Marking cart {} as converted to order", cart.getId());

        cart.setStatus(Cart.CartStatus.CONVERTED_TO_ORDER);
        cartRepository.save(cart);

        log.info("Marked cart {} as converted to order", cart.getId());
    }

    /**
     * Create empty cart for display purposes (not persisted)
     */
    private Cart createEmptyCart(String sessionId) {
        Cart emptyCart = new Cart();
        emptyCart.setSessionId(sessionId);
        emptyCart.setStatus(Cart.CartStatus.ACTIVE);
        return emptyCart;
    }

    /**
     * Create new cart
     */
    private Cart createNewCart(String sessionId) {
        Cart cart = new Cart();
        cart.setSessionId(sessionId);
        cart.setStatus(Cart.CartStatus.ACTIVE);
        cart.extendExpiration(CART_EXPIRATION_HOURS);
        return cart;
    }

    /**
     * Clean up duplicate carts immediately and return the primary cart
     */
    @Transactional
    protected Cart cleanupDuplicateCartsImmediate(List<Cart> carts) {
        if (carts.size() <= 1) return carts.get(0);

        log.warn("=== CLEANING UP {} DUPLICATE CARTS ===", carts.size());

        // Use the most recent cart as primary
        Cart primaryCart = carts.get(0);
        List<Cart> duplicates = carts.subList(1, carts.size());

        log.info("Primary cart: ID={}, Items={}", primaryCart.getId(), primaryCart.getTotalItems());

        // Merge items from duplicate carts into primary cart
        for (Cart duplicate : duplicates) {
            log.info("Processing duplicate cart: ID={}, Items={}", duplicate.getId(), duplicate.getTotalItems());

            // Add each item from duplicate to primary cart
            for (var item : duplicate.getItems()) {
                try {
                    log.debug("Merging item: Product={}, Quantity={}",
                            item.getProduct().getId(), item.getQuantity());
                    primaryCart.addItem(item.getProduct(), item.getQuantity());
                } catch (Exception e) {
                    log.error("Error merging item from duplicate cart {}", duplicate.getId(), e);
                }
            }

            // Delete the duplicate cart
            cartRepository.delete(duplicate);
            log.info("Deleted duplicate cart: ID={}", duplicate.getId());
        }

        // Save the primary cart with merged items
        primaryCart.prepareForSave();
        Cart savedPrimaryCart = cartRepository.save(primaryCart);

        log.info("=== CLEANUP COMPLETE ===");
        log.info("Final primary cart: ID={}, Items={}, Total=${}",
                savedPrimaryCart.getId(), savedPrimaryCart.getTotalItems(), savedPrimaryCart.getTotalAmount());

        return savedPrimaryCart;
    }

    /**
     * Clean up duplicate carts, keeping the most recent one
     */
    @Transactional
    protected void cleanupDuplicateCarts(List<Cart> carts) {
        cleanupDuplicateCartsImmediate(carts);
    }

    /**
     * Scheduled task to clean up expired carts
     */
    @Scheduled(fixedRate = 3600000) // Run every hour
    @Transactional
    public void cleanupExpiredCarts() {
        LocalDateTime now = LocalDateTime.now();

        try {
            // Mark expired carts
            int markedExpired = cartRepository.markExpiredCarts(
                    now, Cart.CartStatus.ACTIVE, Cart.CartStatus.EXPIRED);

            if (markedExpired > 0) {
                log.info("Marked {} carts as expired", markedExpired);
            }

            // Delete old expired carts (older than 7 days)
            LocalDateTime cutoff = now.minusDays(7);
            int deleted = cartRepository.deleteOldExpiredCarts(Cart.CartStatus.EXPIRED, cutoff);

            if (deleted > 0) {
                log.info("Deleted {} old expired carts", deleted);
            }
        } catch (Exception e) {
            log.error("Error during cart cleanup", e);
        }
    }

    /**
     * Admin methods
     */

    @Transactional(readOnly = true)
    public Optional<Cart> findById(Long id) {
        return cartRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public long getActiveCartCount() {
        return cartRepository.countByStatus(Cart.CartStatus.ACTIVE);
    }

    @Transactional(readOnly = true)
    public List<Cart> findCartsWithItems() {
        // Find all active carts and filter those with items
        return cartRepository.findByStatusOrderByUpdatedAtDesc(Cart.CartStatus.ACTIVE)
                .stream()
                .filter(cart -> !cart.isEmpty())
                .toList();
    }
}
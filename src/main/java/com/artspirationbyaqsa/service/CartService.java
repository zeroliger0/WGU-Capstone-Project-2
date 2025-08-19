package com.artspirationbyaqsa.service;

import com.artspirationbyaqsa.model.Cart;
import com.artspirationbyaqsa.model.CartItem;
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
@Transactional
public class CartService {

    private final CartRepository cartRepository;
    private final ProductRepository productRepository;

    private static final int CART_EXPIRATION_HOURS = 24;

    /**
     * Get or create cart for session - handles duplicate carts
     */
    public Cart getOrCreateCart(HttpSession session) {
        String sessionId = session.getId();
        log.info("=== GET OR CREATE CART ===");
        log.info("Session ID: {}", sessionId);

        // Find all active carts for this session
        List<Cart> existingCarts = cartRepository.findBySessionIdAndStatusOrderByCreatedAtDesc(
                sessionId, Cart.CartStatus.ACTIVE);

        log.info("Found {} existing carts for session", existingCarts.size());

        if (!existingCarts.isEmpty()) {
            // Use the most recent cart
            Cart cart = existingCarts.get(0);
            log.info("Using existing cart: ID={}, Items={}", cart.getId(), cart.getTotalItems());

            // If there are duplicates, clean them up
            if (existingCarts.size() > 1) {
                log.warn("Found {} duplicate carts for session {}, cleaning up", existingCarts.size(), sessionId);
                cleanupDuplicateCarts(existingCarts);
            }

            // Extend expiration on access
            cart.extendExpiration(CART_EXPIRATION_HOURS);
            Cart savedCart = cartRepository.save(cart);
            log.info("Cart extended and saved: ID={}", savedCart.getId());
            return savedCart;
        }

        // Create new cart
        log.info("Creating new cart for session {}", sessionId);
        Cart newCart = new Cart();
        newCart.setSessionId(sessionId);
        newCart.setStatus(Cart.CartStatus.ACTIVE);
        newCart.extendExpiration(CART_EXPIRATION_HOURS);

        Cart savedCart = cartRepository.save(newCart);
        log.info("New cart created: ID={}", savedCart.getId());
        return savedCart;
    }

    /**
     * Clean up duplicate carts, keeping the most recent one
     */
    private void cleanupDuplicateCarts(List<Cart> carts) {
        if (carts.size() <= 1) return;

        // Keep the first (most recent) cart, delete the rest
        Cart keepCart = carts.get(0);
        List<Cart> duplicates = carts.subList(1, carts.size());

        for (Cart duplicate : duplicates) {
            // Merge items from duplicate carts into the main cart
            duplicate.getItems().forEach(item -> {
                try {
                    keepCart.addItem(item.getProduct(), item.getQuantity());
                } catch (Exception e) {
                    log.error("Error merging cart item from duplicate cart", e);
                }
            });

            // Delete the duplicate cart
            cartRepository.delete(duplicate);
            log.debug("Deleted duplicate cart with ID: {}", duplicate.getId());
        }

        // Recalculate total and save the main cart
        keepCart.calculateTotalAmount();
        cartRepository.save(keepCart);
    }

    /**
     * Add product to cart
     */
    /**
     * Add product to cart - FIXED VERSION
     * This version ensures that clicking "Add to Cart" sets quantity to 1,
     * not adds to existing quantity
     */
    public Cart addToCart(HttpSession session, Long productId, int quantity) {
        Cart cart = getOrCreateCart(session);

        Optional<Product> productOpt = productRepository.findById(productId);
        if (productOpt.isEmpty()) {
            throw new IllegalArgumentException("Product not found");
        }

        Product product = productOpt.get();
        if (!Boolean.TRUE.equals(product.getIsAvailable())) {
            throw new IllegalArgumentException("Product is not available");
        }

        // Check if item already exists in cart
        CartItem existingItem = cart.getItems().stream()
                .filter(item -> item.getProduct().getId().equals(productId))
                .findFirst()
                .orElse(null);

        if (existingItem != null) {
            // FIXED: When adding from product page, SET quantity to 1 (don't add to existing)
            // This prevents multiple clicks from accumulating
            log.debug("Product {} already in cart, setting quantity to 1", productId);
            existingItem.setQuantity(1);  // Always set to 1, not add
            existingItem.calculateSubtotal();
        } else {
            // Create new cart item
            log.debug("Adding new product {} to cart with quantity {}", productId, quantity);
            CartItem newItem = new CartItem();
            newItem.setCart(cart);
            newItem.setProduct(product);
            newItem.setQuantity(quantity);  // Usually 1 from "Add to Cart" button
            newItem.setPrice(product.getPrice());
            newItem.calculateSubtotal();
            cart.getItems().add(newItem);
        }

        cart.calculateTotalAmount();

        Cart savedCart = cartRepository.save(cart);
        log.debug("Cart saved with {} total items", savedCart.getTotalItems());

        return savedCart;
    }

    /**
     * Remove product from cart
     */
    public Cart removeFromCart(HttpSession session, Long productId) {
        Cart cart = getOrCreateCart(session);

        Optional<Product> productOpt = productRepository.findById(productId);
        if (productOpt.isPresent()) {
            cart.removeItem(productOpt.get());
            return cartRepository.save(cart);
        }

        return cart;
    }

    /**
     * Update item quantity in cart
     */
    public Cart updateCartItemQuantity(HttpSession session, Long productId, int quantity) {
        Cart cart = getOrCreateCart(session);

        Optional<Product> productOpt = productRepository.findById(productId);
        if (productOpt.isPresent()) {
            cart.updateItemQuantity(productOpt.get(), quantity);
            return cartRepository.save(cart);
        }

        return cart;
    }

    /**
     * Clear all items from cart
     */
    public Cart clearCart(HttpSession session) {
        Cart cart = getOrCreateCart(session);
        cart.clearItems();
        return cartRepository.save(cart);
    }

    /**
     * Get cart for session (returns empty cart if none exists) - handles duplicates
     */
    public Cart getCart(HttpSession session) {
        String sessionId = session.getId();
        log.info("=== GET CART (READ-ONLY) ===");
        log.info("Session ID: {}", sessionId);

        // Find all active carts for this session
        List<Cart> existingCarts = cartRepository.findBySessionIdAndStatusOrderByCreatedAtDesc(
                sessionId, Cart.CartStatus.ACTIVE);

        log.info("Found {} existing carts for session", existingCarts.size());

        if (existingCarts.isEmpty()) {
            log.info("No existing carts found, returning empty cart");
            // Return empty cart if none exists
            Cart emptyCart = new Cart();
            emptyCart.setSessionId(sessionId);
            return emptyCart;
        }

        // Use the most recent cart
        Cart cart = existingCarts.get(0);
        log.info("Using existing cart: ID={}, Items={}, Total=${}",
                cart.getId(), cart.getTotalItems(), cart.getTotalAmount());

        // If there are duplicates, clean them up
        if (existingCarts.size() > 1) {
            log.warn("Found {} duplicate carts for session {} in getCart, cleaning up", existingCarts.size(), sessionId);
            cleanupDuplicateCarts(existingCarts);
            // Reload the cart after cleanup
            cart = cartRepository.findById(cart.getId()).orElse(cart);
            log.info("Cart reloaded after cleanup: ID={}", cart.getId());
        }

        return cart;
    }

    /**
     * Convert cart to order (mark as converted)
     */
    public void markCartAsConverted(Cart cart) {
        cart.setStatus(Cart.CartStatus.CONVERTED_TO_ORDER);
        cartRepository.save(cart);
    }

    /**
     * Get cart item count for session
     */
    public int getCartItemCount(HttpSession session) {
        Cart cart = getCart(session);
        return cart.getTotalItems();
    }

    /**
     * Associate cart with customer email
     */
    public Cart associateCartWithCustomer(HttpSession session, String customerEmail) {
        Cart cart = getOrCreateCart(session);
        cart.setCustomerEmail(customerEmail);
        return cartRepository.save(cart);
    }

    /**
     * Scheduled task to clean up expired carts
     */
    @Scheduled(fixedRate = 3600000) // Run every hour
    public void cleanupExpiredCarts() {
        LocalDateTime now = LocalDateTime.now();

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
    }

    /**
     * Get cart by ID (for admin purposes)
     */
    public Optional<Cart> findById(Long id) {
        return cartRepository.findById(id);
    }

    /**
     * Get statistics for dashboard
     */
    public long getActiveCartCount() {
        return cartRepository.countByStatus(Cart.CartStatus.ACTIVE);
    }
}
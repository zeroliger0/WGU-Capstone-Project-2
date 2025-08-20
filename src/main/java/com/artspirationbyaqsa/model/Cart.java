package com.artspirationbyaqsa.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Cart entity for managing shopping cart items
 */
@Entity
@Table(name = "carts",
        indexes = {
                @Index(name = "idx_session_status", columnList = "session_id, status"),
                @Index(name = "idx_expires_at", columnList = "expires_at")
        },
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_session_active",
                        columnNames = {"session_id", "status"})
        })
@Data
@EqualsAndHashCode(callSuper = true)
@Slf4j
public class Cart extends BaseEntity {

    @Version
    private Long version;  // Add this line

    @Column(name = "session_id", nullable = false)
    private String sessionId;

    @Column(name = "customer_email")
    private String customerEmail;

    @OneToMany(mappedBy = "cart", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    private List<CartItem> items = new ArrayList<>();

    @Column(name = "total_amount", precision = 10, scale = 2)
    private BigDecimal totalAmount = BigDecimal.ZERO;

    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private CartStatus status = CartStatus.ACTIVE;

    public enum CartStatus {
        ACTIVE,
        EXPIRED,
        CONVERTED_TO_ORDER,
        ABANDONED
    }

    /**
     * Add item to cart - THREAD-SAFE VERSION
     */
    public void addItem(Product product, int quantityToAdd) {
        if (product == null || quantityToAdd <= 0) {
            log.warn("Cannot add item: product is null or quantity is <= 0");
            return;
        }

        // CRITICAL: Always consolidate BEFORE adding new items
        consolidateDuplicateItems(product.getId());

        CartItem existingItem = findItemByProductId(product.getId());

        if (existingItem != null) {
            // Product already exists - add to existing quantity
            int oldQuantity = existingItem.getQuantity();
            int newQuantity = oldQuantity + quantityToAdd;
            existingItem.setQuantity(newQuantity);
            existingItem.calculateSubtotal();
            log.debug("Updated existing cart item for product {}: quantity {} -> {}",
                    product.getId(), oldQuantity, newQuantity);
        } else {
            // Create new cart item
            CartItem newItem = new CartItem();
            newItem.setCart(this);
            newItem.setProduct(product);
            newItem.setQuantity(quantityToAdd);
            newItem.setPrice(product.getPrice());
            newItem.calculateSubtotal();
            items.add(newItem);
            log.debug("Added new cart item for product {}: quantity {}", product.getId(), quantityToAdd);
        }

        recalculateTotal();
        log.debug("Cart addItem completed for product {}, cart now has {} total items",
                product.getId(), getTotalItems());
    }

    /**
     * Set item quantity - sets absolute quantity (used for quantity updates from cart page)
     */
    public void setItemQuantity(Product product, int quantity) {
        if (product == null) {
            log.warn("Cannot set item quantity: product is null");
            return;
        }

        if (quantity <= 0) {
            removeItem(product);
            return;
        }

        CartItem existingItem = findItemByProductId(product.getId());
        if (existingItem != null) {
            existingItem.setQuantity(quantity);
            existingItem.calculateSubtotal();
            log.debug("Set cart item quantity for product {}: {}", product.getId(), quantity);
            recalculateTotal();
        } else {
            log.warn("Cannot set quantity: product {} not found in cart", product.getId());
        }
    }

    /**
     * Remove item from cart completely
     */
    public void removeItem(Product product) {
        if (product == null || product.getId() == null) {
            log.warn("Cannot remove item: product or product ID is null");
            return;
        }

        boolean removed = items.removeIf(item ->
                item.getProduct() != null &&
                        item.getProduct().getId() != null &&
                        item.getProduct().getId().equals(product.getId())
        );

        if (removed) {
            log.debug("Removed cart item for product {}", product.getId());
            recalculateTotal();
        } else {
            log.warn("Product {} not found in cart for removal", product.getId());
        }
    }

    /**
     * Clear all items from cart
     */
    public void clearAllItems() {
        items.clear();
        recalculateTotal();
        log.debug("Cleared all items from cart");
    }

    /**
     * Find cart item by product ID
     */
    private CartItem findItemByProductId(Long productId) {
        if (productId == null) {
            return null;
        }

        return items.stream()
                .filter(item -> item.getProduct() != null &&
                        item.getProduct().getId() != null &&
                        item.getProduct().getId().equals(productId))
                .findFirst()
                .orElse(null);
    }

    /**
     * Recalculate total amount for all items
     */
    public void recalculateTotal() {
        this.totalAmount = items.stream()
                .filter(item -> item.getSubtotal() != null)
                .map(CartItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        log.debug("Recalculated cart total: ${}", totalAmount);
    }

    /**
     * Get total number of items in cart (sum of all quantities)
     */
    public int getTotalItems() {
        return items.stream()
                .mapToInt(CartItem::getQuantity)
                .sum();
    }

    /**
     * Get total number of unique products in cart
     */
    public int getUniqueItemCount() {
        return items.size();
    }

    /**
     * Check if cart is empty
     */
    public boolean isEmpty() {
        return items.isEmpty();
    }

    /**
     * Check if cart contains a specific product
     */
    public boolean containsProduct(Long productId) {
        return findItemByProductId(productId) != null;
    }

    /**
     * Get quantity of a specific product in cart
     */
    public int getProductQuantity(Long productId) {
        CartItem item = findItemByProductId(productId);
        return item != null ? item.getQuantity() : 0;
    }

    /**
     * Check if cart is expired
     */
    public boolean isExpired() {
        return expiresAt != null && expiresAt.isBefore(LocalDateTime.now());
    }

    /**
     * Extend cart expiration
     */
    public void extendExpiration(int hours) {
        this.expiresAt = LocalDateTime.now().plusHours(hours);
        log.debug("Extended cart expiration by {} hours to {}", hours, expiresAt);
    }

    /**
     * Validate cart state - called manually when needed
     */
    public boolean isValid() {
        // Remove any items with null products or invalid quantities
        boolean hasInvalidItems = items.removeIf(item ->
                item.getProduct() == null ||
                        item.getQuantity() == null ||
                        item.getQuantity() <= 0 ||
                        item.getPrice() == null
        );

        if (hasInvalidItems) {
            log.warn("Removed invalid items from cart");
        }

        // Consolidate any duplicate items
        consolidateAllDuplicateItems();

        recalculateTotal();
        return true;
    }

    /**
     * Consolidate all duplicate items in the cart
     */
    private void consolidateAllDuplicateItems() {
        Map<Long, List<CartItem>> itemsByProduct = items.stream()
                .filter(item -> item.getProduct() != null && item.getProduct().getId() != null)
                .collect(Collectors.groupingBy(item -> item.getProduct().getId()));

        boolean foundDuplicates = false;

        for (Map.Entry<Long, List<CartItem>> entry : itemsByProduct.entrySet()) {
            List<CartItem> productItems = entry.getValue();
            if (productItems.size() > 1) {
                foundDuplicates = true;
                consolidateDuplicateItems(entry.getKey());
            }
        }

        if (foundDuplicates) {
            log.info("Consolidated duplicate items during validation");
        }
    }

    /**
     * Consolidate duplicate items for the same product
     * This handles race conditions where multiple requests create duplicate items
     */
    private void consolidateDuplicateItems(Long productId) {
        if (productId == null) {
            return;
        }

        List<CartItem> duplicateItems = items.stream()
                .filter(item -> item.getProduct() != null &&
                        item.getProduct().getId() != null &&
                        item.getProduct().getId().equals(productId))
                .collect(Collectors.toList());

        if (duplicateItems.size() <= 1) {
            return; // No duplicates
        }

        log.warn("Found {} duplicate items for product {}, consolidating", duplicateItems.size(), productId);

        // Keep the first item and merge quantities from others
        CartItem primaryItem = duplicateItems.get(0);
        int totalQuantity = primaryItem.getQuantity();

        // Sum quantities from duplicate items and remove them
        for (int i = 1; i < duplicateItems.size(); i++) {
            CartItem duplicate = duplicateItems.get(i);
            totalQuantity += duplicate.getQuantity();
            items.remove(duplicate);
            log.debug("Consolidated duplicate item: added {} quantity", duplicate.getQuantity());
        }

        // Update the primary item with consolidated quantity
        primaryItem.setQuantity(totalQuantity);
        primaryItem.calculateSubtotal();

        log.info("Consolidated {} duplicate items for product {} into quantity {}",
                duplicateItems.size(), productId, totalQuantity);
    }

    /**
     * Manual method to ensure totals are calculated before saving
     * Call this before saving the cart if needed
     */
    public void prepareForSave() {
        // First validate and consolidate
        isValid();

        // Then recalculate (isValid already does this, but being explicit)
        recalculateTotal();

        // Ensure expiration is set
        if (expiresAt == null) {
            extendExpiration(24); // Default 24 hours
        }
    }
}
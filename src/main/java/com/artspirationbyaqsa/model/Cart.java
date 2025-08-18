package com.artspirationbyaqsa.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Cart entity for managing shopping cart items
 */
@Entity
@Table(name = "carts",
        indexes = {
                @Index(name = "idx_session_status", columnList = "session_id, status"),
                @Index(name = "idx_expires_at", columnList = "expires_at")
        })
@Data
@EqualsAndHashCode(callSuper = true)
public class Cart extends BaseEntity {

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
     * Add item to cart or update quantity if already exists
     */
    /**
     * Add item to cart or update quantity if already exists
     * FIXED VERSION - prevents duplicate quantity accumulation
     */
    public void addItem(Product product, int quantity) {
        if (product == null || quantity <= 0) {
            return;
        }

        CartItem existingItem = findItemByProduct(product);

        if (existingItem != null) {
            // PROBLEM WAS HERE: This was ADDING to existing quantity
            // FIXED: Set quantity instead of adding to it
            existingItem.setQuantity(quantity);  // Changed from: existingItem.getQuantity() + quantity
            existingItem.calculateSubtotal();
            //log.debug("Updated existing item quantity to {}", quantity);
        } else {
            // Create new item
            CartItem newItem = new CartItem();
            newItem.setCart(this);
            newItem.setProduct(product);
            newItem.setQuantity(quantity);
            newItem.setPrice(product.getPrice());
            newItem.calculateSubtotal();
            items.add(newItem);
            //log.debug("Added new item with quantity {}", quantity);
        }

        calculateTotalAmount();
    }

    /**
     * Find cart item by product
     */
    private CartItem findItemByProduct(Product product) {
        if (product == null || product.getId() == null) {
            return null;
        }

        return items.stream()
                .filter(item -> item.getProduct() != null &&
                        item.getProduct().getId() != null &&
                        item.getProduct().getId().equals(product.getId()))
                .findFirst()
                .orElse(null);
    }

    /**
     * Remove item from cart
     */
    public void removeItem(Product product) {
        if (product == null || product.getId() == null) {
            return;
        }

        items.removeIf(item -> item.getProduct() != null &&
                item.getProduct().getId() != null &&
                item.getProduct().getId().equals(product.getId()));
        calculateTotalAmount();
    }

    /**
     * Update item quantity
     */
    public void updateItemQuantity(Product product, int quantity) {
        CartItem item = findItemByProduct(product);
        if (item != null) {
            if (quantity <= 0) {
                removeItem(product);
            } else {
                item.setQuantity(quantity);
                item.calculateSubtotal();
                calculateTotalAmount();
            }
        }
    }

    /**
     * Calculate total amount for all items
     */
    public void calculateTotalAmount() {
        this.totalAmount = items.stream()
                .map(CartItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Get total number of items in cart
     */
    public int getTotalItems() {
        return items.stream()
                .mapToInt(CartItem::getQuantity)
                .sum();
    }

    /**
     * Check if cart is empty
     */
    public boolean isEmpty() {
        return items.isEmpty();
    }

    /**
     * Clear all items from cart
     */
    public void clearItems() {
        items.clear();
        calculateTotalAmount();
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
    }

    /**
     * Lifecycle method to calculate total before persistence
     */
    @PrePersist
    @PreUpdate
    public void prePersist() {
        calculateTotalAmount();
    }
}
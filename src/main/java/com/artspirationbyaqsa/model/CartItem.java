package com.artspirationbyaqsa.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;

/**
 * Cart item entity representing individual products in a shopping cart
 */
@Entity
@Table(name = "cart_items")
@Data
@EqualsAndHashCode(callSuper = true)
public class CartItem extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cart_id", nullable = false)
    private Cart cart;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(name = "quantity", nullable = false)
    private Integer quantity = 1;

    @Column(name = "price", precision = 10, scale = 2, nullable = false)
    private BigDecimal price;

    @Column(name = "subtotal", precision = 10, scale = 2)
    private BigDecimal subtotal;

    /**
     * Calculate subtotal (price * quantity)
     */
    public void calculateSubtotal() {
        if (price != null && quantity != null) {
            this.subtotal = price.multiply(BigDecimal.valueOf(quantity));
        } else {
            this.subtotal = BigDecimal.ZERO;
        }
    }

    /**
     * Get product title for display
     */
    public String getProductTitle() {
        return product != null ? product.getTitle() : "Unknown Product";
    }

    /**
     * Get product image URL for display
     */
    public String getProductImageUrl() {
        return product != null ? product.getDisplayImageUrl() : "/images/no-image.png";
    }

    /**
     * Check if product is still available
     */
    public boolean isProductAvailable() {
        return product != null && Boolean.TRUE.equals(product.getIsAvailable());
    }

    /**
     * Set price from product if not already set
     */
    @PrePersist
    @PreUpdate
    public void updatePriceFromProduct() {
        if (product != null && price == null) {
            this.price = product.getPrice();
        }
        calculateSubtotal();
    }
}
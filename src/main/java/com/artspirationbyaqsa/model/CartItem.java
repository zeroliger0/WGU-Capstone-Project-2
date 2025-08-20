package com.artspirationbyaqsa.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;

/**
 * CartItem entity representing individual items in a shopping cart
 */
@Entity
@Table(name = "cart_items",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_cart_product",
                        columnNames = {"cart_id", "product_id"})
        })
@Data
@EqualsAndHashCode(callSuper = true)
public class CartItem extends BaseEntity {

    @Version
    private Long version;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cart_id", nullable = false)
    private Cart cart;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    @Column(name = "price", nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name = "subtotal", precision = 10, scale = 2)
    private BigDecimal subtotal;

    /**
     * Calculate subtotal when quantity or price changes
     * Call this manually whenever you change quantity or price
     */
    public void calculateSubtotal() {
        if (quantity != null && price != null) {
            this.subtotal = price.multiply(BigDecimal.valueOf(quantity));
        } else {
            this.subtotal = BigDecimal.ZERO;
        }
    }

    // Getters for template access
    public String getProductTitle() {
        return product != null ? product.getTitle() : "Unknown Product";
    }

    public String getProductImageUrl() {
        return product != null ? product.getImageUrl() : "/images/no-image.png";
    }

    public Boolean getProductAvailable() {
        return product != null ? product.getIsAvailable() : false;
    }

    /**
     * Set quantity and automatically calculate subtotal
     */
    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
        calculateSubtotal();
    }

    /**
     * Set price and automatically calculate subtotal
     */
    public void setPrice(BigDecimal price) {
        this.price = price;
        calculateSubtotal();
    }
}
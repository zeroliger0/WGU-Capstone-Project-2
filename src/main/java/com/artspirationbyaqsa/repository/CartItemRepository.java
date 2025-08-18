package com.artspirationbyaqsa.repository;

import com.artspirationbyaqsa.model.CartItem;
import com.artspirationbyaqsa.model.Cart;
import com.artspirationbyaqsa.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for CartItem entities
 */
@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    /**
     * Find cart items by cart
     */
    List<CartItem> findByCart(Cart cart);

    /**
     * Find cart item by cart and product
     */
    Optional<CartItem> findByCartAndProduct(Cart cart, Product product);

    /**
     * Find cart items by product (useful for checking product usage)
     */
    List<CartItem> findByProduct(Product product);

    /**
     * Delete cart items by cart
     */
    @Modifying
    @Query("DELETE FROM CartItem ci WHERE ci.cart = :cart")
    void deleteByCart(@Param("cart") Cart cart);

    /**
     * Delete cart items by cart and product
     */
    @Modifying
    @Query("DELETE FROM CartItem ci WHERE ci.cart = :cart AND ci.product = :product")
    void deleteByCartAndProduct(@Param("cart") Cart cart, @Param("product") Product product);

    /**
     * Count items in cart
     */
    @Query("SELECT COUNT(ci) FROM CartItem ci WHERE ci.cart = :cart")
    long countByCart(@Param("cart") Cart cart);

    /**
     * Get total quantity for cart
     */
    @Query("SELECT SUM(ci.quantity) FROM CartItem ci WHERE ci.cart = :cart")
    Integer getTotalQuantityByCart(@Param("cart") Cart cart);

    /**
     * Find carts containing a specific product
     */
    @Query("SELECT DISTINCT ci.cart FROM CartItem ci WHERE ci.product = :product")
    List<Cart> findCartsByProduct(@Param("product") Product product);
}
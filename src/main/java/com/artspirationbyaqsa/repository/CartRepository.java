package com.artspirationbyaqsa.repository;

import com.artspirationbyaqsa.model.Cart;
import com.artspirationbyaqsa.model.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository for Cart entities
 */
@Repository
public interface CartRepository extends JpaRepository<Cart, Long> {

    /**
     * Find active cart by session ID
     */
    Optional<Cart> findBySessionIdAndStatus(String sessionId, Cart.CartStatus status);

    /**
     * Find active carts by session ID ordered by creation date (most recent first)
     * This helps handle duplicate carts
     */
    List<Cart> findBySessionIdAndStatusOrderByCreatedAtDesc(String sessionId, Cart.CartStatus status);

    /**
     * Find cart by customer email and status
     */
    Optional<Cart> findByCustomerEmailAndStatus(String customerEmail, Cart.CartStatus status);

    /**
     * Find all expired carts
     */
    @Query("SELECT c FROM Cart c WHERE c.expiresAt < :now AND c.status = :status")
    List<Cart> findExpiredCarts(@Param("now") LocalDateTime now, @Param("status") Cart.CartStatus status);

    /**
     * Find cart item by cart ID and product ID to prevent duplicates
     */
    @Query("SELECT ci FROM CartItem ci WHERE ci.cart.id = :cartId AND ci.product.id = :productId")
    Optional<CartItem> findCartItemByCartIdAndProductId(@Param("cartId") Long cartId, @Param("productId") Long productId);

    /**
     * Update cart status for expired carts
     */
    @Modifying
    @Query("UPDATE Cart c SET c.status = :newStatus WHERE c.expiresAt < :now AND c.status = :currentStatus")
    int markExpiredCarts(@Param("now") LocalDateTime now,
                         @Param("currentStatus") Cart.CartStatus currentStatus,
                         @Param("newStatus") Cart.CartStatus newStatus);

    /**
     * Delete old expired carts
     */
    @Modifying
    @Query("DELETE FROM Cart c WHERE c.status = :status AND c.updatedAt < :cutoffDate")
    int deleteOldExpiredCarts(@Param("status") Cart.CartStatus status,
                              @Param("cutoffDate") LocalDateTime cutoffDate);

    /**
     * Count active carts
     */
    long countByStatus(Cart.CartStatus status);

    /**
     * Find carts by status ordered by updated date
     */
    List<Cart> findByStatusOrderByUpdatedAtDesc(Cart.CartStatus status);

    /**
     * Delete duplicate carts for cleanup
     */
    @Modifying
    @Query("DELETE FROM Cart c WHERE c.sessionId = :sessionId AND c.status = :status AND c.id NOT IN :keepIds")
    int deleteDuplicateCartsExcept(@Param("sessionId") String sessionId,
                                   @Param("status") Cart.CartStatus status,
                                   @Param("keepIds") List<Long> keepIds);
}
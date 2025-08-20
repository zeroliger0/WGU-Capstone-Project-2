package com.artspirationbyaqsa.repository;

import com.artspirationbyaqsa.model.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Order repository extending BaseRepository (Inheritance)
 */
@Repository
public interface OrderRepository extends BaseRepository<Order> {

    // Search functionality with multiple criteria
    @Query("SELECT o FROM Order o LEFT JOIN FETCH o.product WHERE " +
            "(:query IS NULL OR LOWER(o.customerName) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(o.customerEmail) LIKE LOWER(CONCAT('%', :query, '%'))) AND " +
            "(:startDate IS NULL OR o.createdAt >= :startDate) AND " +
            "(:endDate IS NULL OR o.createdAt <= :endDate) AND " +
            "(:status IS NULL OR o.status = :status)")
    Page<Order> searchOrders(@Param("query") String query,
                             @Param("startDate") LocalDateTime startDate,
                             @Param("endDate") LocalDateTime endDate,
                             @Param("status") Order.OrderStatus status,
                             Pageable pageable);

    List<Order> findByStatusOrderByCreatedAtDesc(Order.OrderStatus status);

    List<Order> findByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate);

    @Query("SELECT SUM(o.totalAmount) FROM Order o WHERE o.status != 'CANCELLED' AND " +
            "(:startDate IS NULL OR o.createdAt >= :startDate) AND " +
            "(:endDate IS NULL OR o.createdAt <= :endDate)")
    BigDecimal calculateTotalRevenue(@Param("startDate") LocalDateTime startDate,
                                     @Param("endDate") LocalDateTime endDate);

    long countByStatus(Order.OrderStatus status);
}
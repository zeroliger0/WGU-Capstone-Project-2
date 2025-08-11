package com.artspirationbyaqsa.service;

import com.artspirationbyaqsa.model.Order;
import com.artspirationbyaqsa.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Order service extending BaseService (Inheritance)
 * Demonstrates polymorphism through search method implementation
 */
@Service
public class OrderService extends BaseService<Order> {

    private final OrderRepository orderRepository;

    @Autowired
    public OrderService(OrderRepository orderRepository) {
        super(orderRepository);
        this.orderRepository = orderRepository;
    }

    // Polymorphic implementation of search method
    @Override
    public Page<Order> search(String query, Pageable pageable) {
        return orderRepository.searchOrders(query, null, null, null, pageable);
    }

    // Advanced search with multiple criteria
    public Page<Order> searchOrders(String query, LocalDateTime startDate, LocalDateTime endDate,
                                    Order.OrderStatus status, Pageable pageable) {
        return orderRepository.searchOrders(query, startDate, endDate, status, pageable);
    }

    public List<Order> findByStatus(Order.OrderStatus status) {
        return orderRepository.findByStatusOrderByCreatedAtDesc(status);
    }

    public List<Order> findByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return orderRepository.findByCreatedAtBetween(startDate, endDate);
    }

    // Override validation with order-specific rules
    @Override
    protected void validate(Order order) {
        super.validate(order);

        if (order.getCustomerName() == null || order.getCustomerName().trim().isEmpty()) {
            throw new IllegalArgumentException("Customer name is required");
        }

        if (order.getProduct() == null) {
            throw new IllegalArgumentException("Product is required");
        }

        if (order.getQuantity() == null || order.getQuantity() < 1) {
            throw new IllegalArgumentException("Quantity must be at least 1");
        }

        if (order.getShippingAddress() == null || order.getShippingAddress().trim().isEmpty()) {
            throw new IllegalArgumentException("Shipping address is required");
        }

        // Calculate total amount
        order.calculateTotalAmount();
    }

    public Order updateStatus(Long id, Order.OrderStatus status) {
        Order order = findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));
        order.setStatus(status);
        return save(order);
    }

    public BigDecimal calculateTotalRevenue(LocalDateTime startDate, LocalDateTime endDate) {
        BigDecimal revenue = orderRepository.calculateTotalRevenue(startDate, endDate);
        return revenue != null ? revenue : BigDecimal.ZERO;
    }

    public long countByStatus(Order.OrderStatus status) {
        return orderRepository.countByStatus(status);
    }
}
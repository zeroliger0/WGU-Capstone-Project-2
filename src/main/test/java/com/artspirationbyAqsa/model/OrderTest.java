package com.artspirationbyaqsa.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Order model
 * Tests business logic and calculations
 */
@DisplayName("Order Model Tests")
class OrderTest {

    private Order order;
    private Product product;

    @BeforeEach
    void setUp() {
        // Create test product
        product = new Product();
        product.setId(1L);
        product.setTitle("Test Product");
        product.setPrice(new BigDecimal("100.00"));
        product.setCategory(Product.ProductCategory.CALLIGRAPHY);

        // Create test order
        order = new Order();
        order.setCustomerName("John Doe");
        order.setCustomerEmail("john@example.com");
        order.setCustomerPhone("555-1234");
        order.setProduct(product);
        order.setQuantity(2);
        order.setShippingAddress("123 Main St");
    }

    @Test
    @DisplayName("Should calculate total amount correctly")
    void testCalculateTotalAmount() {
        // Act
        order.calculateTotalAmount();

        // Assert
        assertEquals(new BigDecimal("200.00"), order.getTotalAmount(),
                "Total should be price ($100) × quantity (2) = $200");
    }

    @Test
    @DisplayName("Should handle null product gracefully")
    void testCalculateTotalAmount_NullProduct() {
        // Arrange
        order.setProduct(null);

        // Act
        order.calculateTotalAmount();

        // Assert
        assertNull(order.getTotalAmount(), "Total should be null when product is null");
    }

    @Test
    @DisplayName("Should handle null quantity gracefully")
    void testCalculateTotalAmount_NullQuantity() {
        // Arrange
        order.setQuantity(null);

        // Act
        order.calculateTotalAmount();

        // Assert
        assertNull(order.getTotalAmount(), "Total should be null when quantity is null");
    }

    @Test
    @DisplayName("Should create order with constructor")
    void testOrderConstructor() {
        // Act
        Order newOrder = new Order("Jane Smith", "jane@example.com", "555-9876",
                product, 1, "456 Oak Ave");

        // Assert
        assertEquals("Jane Smith", newOrder.getCustomerName());
        assertEquals("jane@example.com", newOrder.getCustomerEmail());
        assertEquals("555-9876", newOrder.getCustomerPhone());
        assertEquals(product, newOrder.getProduct());
        assertEquals(1, newOrder.getQuantity());
        assertEquals("456 Oak Ave", newOrder.getShippingAddress());
        assertEquals(Order.OrderStatus.PENDING, newOrder.getStatus());
        assertEquals(new BigDecimal("100.00"), newOrder.getTotalAmount());
    }

    @Test
    @DisplayName("Should have correct default status")
    void testDefaultStatus() {
        // Arrange
        Order newOrder = new Order();

        // Assert
        assertEquals(Order.OrderStatus.PENDING, newOrder.getStatus(),
                "Default status should be PENDING");
    }

    @Test
    @DisplayName("Should calculate different quantities correctly")
    void testCalculateTotalAmount_DifferentQuantities() {
        // Test quantity 1
        order.setQuantity(1);
        order.calculateTotalAmount();
        assertEquals(new BigDecimal("100.00"), order.getTotalAmount());

        // Test quantity 3
        order.setQuantity(3);
        order.calculateTotalAmount();
        assertEquals(new BigDecimal("300.00"), order.getTotalAmount());

        // Test quantity 5
        order.setQuantity(5);
        order.calculateTotalAmount();
        assertEquals(new BigDecimal("500.00"), order.getTotalAmount());
    }
}
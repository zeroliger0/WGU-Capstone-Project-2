package com.artspirationbyaqsa.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Cart model
 * Tests shopping cart calculations and item management
 */
@DisplayName("Cart Model Tests")
class CartTest {

    private Cart cart;
    private Product product1;
    private Product product2;

    @BeforeEach
    void setUp() {
        cart = new Cart();
        cart.setSessionId("test-session-123");

        // Create test products
        product1 = new Product();
        product1.setId(1L);
        product1.setTitle("Product 1");
        product1.setPrice(new BigDecimal("100.00"));
        product1.setIsAvailable(true);

        product2 = new Product();
        product2.setId(2L);
        product2.setTitle("Product 2");
        product2.setPrice(new BigDecimal("150.00"));
        product2.setIsAvailable(true);
    }

    @Test
    @DisplayName("Should start with empty cart")
    void testEmptyCart() {
        // Assert
        assertTrue(cart.isEmpty(), "New cart should be empty");
        assertEquals(0, cart.getTotalItems(), "Empty cart should have 0 items");
        assertEquals(BigDecimal.ZERO, cart.getTotalAmount(), "Empty cart should have $0 total");
    }

    @Test
    @DisplayName("Should add item to cart correctly")
    void testAddItem() {
        // Act
        cart.addItem(product1, 2);

        // Assert
        assertFalse(cart.isEmpty(), "Cart should not be empty after adding item");
        assertEquals(2, cart.getTotalItems(), "Cart should have 2 total items");
        assertEquals(new BigDecimal("200.00"), cart.getTotalAmount(), "Total should be $100 × 2 = $200");
        assertEquals(1, cart.getItems().size(), "Cart should have 1 unique product");
    }

    @Test
    @DisplayName("Should update quantity when adding same product")
    void testAddItem_SameProduct() {
        // Arrange
        cart.addItem(product1, 1);

        // Act
        cart.addItem(product1, 3); // Should set quantity to 3, not add to existing

        // Assert
        assertEquals(3, cart.getTotalItems(), "Cart should have 3 total items");
        assertEquals(new BigDecimal("300.00"), cart.getTotalAmount(), "Total should be $100 × 3 = $300");
        assertEquals(1, cart.getItems().size(), "Cart should still have 1 unique product");
    }

    @Test
    @DisplayName("Should add multiple different products")
    void testAddItem_MultipleProducts() {
        // Act
        cart.addItem(product1, 2);
        cart.addItem(product2, 1);

        // Assert
        assertEquals(3, cart.getTotalItems(), "Cart should have 3 total items");
        assertEquals(new BigDecimal("350.00"), cart.getTotalAmount(), "Total should be $200 + $150 = $350");
        assertEquals(2, cart.getItems().size(), "Cart should have 2 unique products");
    }

    @Test
    @DisplayName("Should remove item from cart")
    void testRemoveItem() {
        // Arrange
        cart.addItem(product1, 2);
        cart.addItem(product2, 1);

        // Act
        cart.removeItem(product1);

        // Assert
        assertEquals(1, cart.getTotalItems(), "Cart should have 1 item after removal");
        assertEquals(new BigDecimal("150.00"), cart.getTotalAmount(), "Total should be $150 after removal");
        assertEquals(1, cart.getItems().size(), "Cart should have 1 unique product");
    }

    @Test
    @DisplayName("Should update item quantity")
    void testUpdateItemQuantity() {
        // Arrange
        cart.addItem(product1, 2);

        // Act
        cart.updateItemQuantity(product1, 5);

        // Assert
        assertEquals(5, cart.getTotalItems(), "Cart should have 5 items after update");
        assertEquals(new BigDecimal("500.00"), cart.getTotalAmount(), "Total should be $100 × 5 = $500");
    }

    @Test
    @DisplayName("Should remove item when quantity set to 0")
    void testUpdateItemQuantity_ZeroQuantity() {
        // Arrange
        cart.addItem(product1, 2);
        cart.addItem(product2, 1);

        // Act
        cart.updateItemQuantity(product1, 0);

        // Assert
        assertEquals(1, cart.getTotalItems(), "Cart should have 1 item after setting quantity to 0");
        assertEquals(new BigDecimal("150.00"), cart.getTotalAmount(), "Total should be $150");
        assertEquals(1, cart.getItems().size(), "Cart should have 1 unique product");
    }

    @Test
    @DisplayName("Should clear all items from cart")
    void testClearItems() {
        // Arrange
        cart.addItem(product1, 2);
        cart.addItem(product2, 3);

        // Act
        cart.clearItems();

        // Assert
        assertTrue(cart.isEmpty(), "Cart should be empty after clearing");
        assertEquals(0, cart.getTotalItems(), "Cart should have 0 items");
        assertEquals(BigDecimal.ZERO, cart.getTotalAmount(), "Total should be $0");
        assertEquals(0, cart.getItems().size(), "Cart should have no products");
    }

    @Test
    @DisplayName("Should handle null product gracefully")
    void testAddItem_NullProduct() {
        // Act
        cart.addItem(null, 1);

        // Assert
        assertTrue(cart.isEmpty(), "Cart should remain empty when adding null product");
        assertEquals(0, cart.getTotalItems(), "Cart should have 0 items");
        assertEquals(BigDecimal.ZERO, cart.getTotalAmount(), "Total should be $0");
    }

    @Test
    @DisplayName("Should handle negative quantity gracefully")
    void testAddItem_NegativeQuantity() {
        // Act
        cart.addItem(product1, -1);

        // Assert
        assertTrue(cart.isEmpty(), "Cart should remain empty when adding negative quantity");
        assertEquals(0, cart.getTotalItems(), "Cart should have 0 items");
        assertEquals(BigDecimal.ZERO, cart.getTotalAmount(), "Total should be $0");
    }

    @Test
    @DisplayName("Should have correct default status")
    void testDefaultStatus() {
        // Assert
        assertEquals(Cart.CartStatus.ACTIVE, cart.getStatus(), "Default status should be ACTIVE");
    }
}
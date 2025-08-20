package com.artspirationbyaqsa.service;

import com.artspirationbyaqsa.model.Cart;
import com.artspirationbyaqsa.model.Product;
import com.artspirationbyaqsa.repository.CartRepository;
import com.artspirationbyaqsa.repository.ProductRepository;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Unit tests for CartService
 * Tests shopping cart functionality
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Cart Service Tests")
class CartServiceTest {

    @Mock
    private CartRepository cartRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private HttpSession httpSession;

    @InjectMocks
    private CartService cartService;

    private Product testProduct;
    private Cart testCart;

    @BeforeEach
    void setUp() {
        // Create test product
        testProduct = new Product();
        testProduct.setId(1L);
        testProduct.setTitle("Test Product");
        testProduct.setPrice(new BigDecimal("100.00"));
        testProduct.setIsAvailable(true);

        // Create test cart
        testCart = new Cart();
        testCart.setId(1L);
        testCart.setSessionId("test-session-123");
        testCart.setStatus(Cart.CartStatus.ACTIVE);
    }

    @Test
    @DisplayName("Should create new cart when none exists")
    void testGetOrCreateCart_NewCart() {
        // Arrange
        String sessionId = "new-session-123";
        when(httpSession.getId()).thenReturn(sessionId);
        when(cartRepository.findBySessionIdAndStatusOrderByCreatedAtDesc(sessionId, Cart.CartStatus.ACTIVE))
                .thenReturn(Arrays.asList());
        when(cartRepository.save(any(Cart.class))).thenReturn(testCart);

        // Act
        Cart result = cartService.getOrCreateCart(httpSession);

        // Assert
        assertNotNull(result, "Cart should be created");
        verify(cartRepository, times(1)).findBySessionIdAndStatusOrderByCreatedAtDesc(sessionId, Cart.CartStatus.ACTIVE);
        verify(cartRepository, times(1)).save(any(Cart.class));
    }

    @Test
    @DisplayName("Should return existing cart when available")
    void testGetOrCreateCart_ExistingCart() {
        // Arrange
        String sessionId = "existing-session-123";
        when(httpSession.getId()).thenReturn(sessionId);
        when(cartRepository.findBySessionIdAndStatusOrderByCreatedAtDesc(sessionId, Cart.CartStatus.ACTIVE))
                .thenReturn(Arrays.asList(testCart));
        when(cartRepository.save(any(Cart.class))).thenReturn(testCart);

        // Act
        Cart result = cartService.getOrCreateCart(httpSession);

        // Assert
        assertNotNull(result, "Existing cart should be returned");
        assertEquals(testCart.getId(), result.getId());
        verify(cartRepository, times(1)).findBySessionIdAndStatusOrderByCreatedAtDesc(sessionId, Cart.CartStatus.ACTIVE);
        verify(cartRepository, times(1)).save(testCart); // For extending expiration
    }

    @Test
    @DisplayName("Should add product to cart successfully")
    void testAddToCart_Success() {
        // Arrange
        String sessionId = "test-session";
        when(httpSession.getId()).thenReturn(sessionId);
        when(cartRepository.findBySessionIdAndStatusOrderByCreatedAtDesc(sessionId, Cart.CartStatus.ACTIVE))
                .thenReturn(Arrays.asList(testCart));
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(cartRepository.save(any(Cart.class))).thenReturn(testCart);

        // Act
        Cart result = cartService.addToCart(httpSession, 1L, 2);

        // Assert
        assertNotNull(result, "Cart should be returned");
        verify(productRepository, times(1)).findById(1L);
        verify(cartRepository, times(2)).save(any(Cart.class)); // Once for get/create, once for add
    }

    @Test
    @DisplayName("Should throw exception when adding non-existent product")
    void testAddToCart_ProductNotFound() {
        // Arrange
        String sessionId = "test-session";
        when(httpSession.getId()).thenReturn(sessionId);
        when(cartRepository.findBySessionIdAndStatusOrderByCreatedAtDesc(sessionId, Cart.CartStatus.ACTIVE))
                .thenReturn(Arrays.asList(testCart));
        when(cartRepository.save(any(Cart.class))).thenReturn(testCart); // Add this mock
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> cartService.addToCart(httpSession, 999L, 1),
                "Should throw exception for non-existent product"
        );

        assertEquals("Product not found", exception.getMessage());
        verify(productRepository, times(1)).findById(999L);
    }

    @Test
    @DisplayName("Should throw exception when adding unavailable product")
    void testAddToCart_ProductUnavailable() {
        // Arrange
        Product unavailableProduct = new Product();
        unavailableProduct.setId(2L);
        unavailableProduct.setTitle("Unavailable Product");
        unavailableProduct.setIsAvailable(false);

        String sessionId = "test-session";
        when(httpSession.getId()).thenReturn(sessionId);
        when(cartRepository.findBySessionIdAndStatusOrderByCreatedAtDesc(sessionId, Cart.CartStatus.ACTIVE))
                .thenReturn(Arrays.asList(testCart));
        when(cartRepository.save(any(Cart.class))).thenReturn(testCart); // Add this mock
        when(productRepository.findById(2L)).thenReturn(Optional.of(unavailableProduct));

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> cartService.addToCart(httpSession, 2L, 1),
                "Should throw exception for unavailable product"
        );

        assertEquals("Product is not available", exception.getMessage());
        verify(productRepository, times(1)).findById(2L);
    }

    @Test
    @DisplayName("Should remove product from cart successfully")
    void testRemoveFromCart() {
        // Arrange
        String sessionId = "test-session";
        when(httpSession.getId()).thenReturn(sessionId);
        when(cartRepository.findBySessionIdAndStatusOrderByCreatedAtDesc(sessionId, Cart.CartStatus.ACTIVE))
                .thenReturn(Arrays.asList(testCart));
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(cartRepository.save(any(Cart.class))).thenReturn(testCart);

        // Act
        Cart result = cartService.removeFromCart(httpSession, 1L);

        // Assert
        assertNotNull(result, "Cart should be returned");
        verify(productRepository, times(1)).findById(1L);
        verify(cartRepository, times(2)).save(any(Cart.class)); // Once for get/create, once for remove
    }

    @Test
    @DisplayName("Should update cart item quantity successfully")
    void testUpdateCartItemQuantity() {
        // Arrange
        String sessionId = "test-session";
        when(httpSession.getId()).thenReturn(sessionId);
        when(cartRepository.findBySessionIdAndStatusOrderByCreatedAtDesc(sessionId, Cart.CartStatus.ACTIVE))
                .thenReturn(Arrays.asList(testCart));
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(cartRepository.save(any(Cart.class))).thenReturn(testCart);

        // Act
        Cart result = cartService.updateCartItemQuantity(httpSession, 1L, 3);

        // Assert
        assertNotNull(result, "Cart should be returned");
        verify(productRepository, times(1)).findById(1L);
        verify(cartRepository, times(2)).save(any(Cart.class)); // Once for get/create, once for update
    }

    @Test
    @DisplayName("Should clear cart successfully")
    void testClearCart() {
        // Arrange
        String sessionId = "test-session";
        when(httpSession.getId()).thenReturn(sessionId);
        when(cartRepository.findBySessionIdAndStatusOrderByCreatedAtDesc(sessionId, Cart.CartStatus.ACTIVE))
                .thenReturn(Arrays.asList(testCart));
        when(cartRepository.save(any(Cart.class))).thenReturn(testCart);

        // Act
        Cart result = cartService.clearCart(httpSession);

        // Assert
        assertNotNull(result, "Cart should be returned");
        verify(cartRepository, times(2)).save(any(Cart.class)); // Once for get/create, once for clear
    }

    @Test
    @DisplayName("Should get cart item count correctly")
    void testGetCartItemCount() {
        // Arrange
        String sessionId = "test-session";
        when(httpSession.getId()).thenReturn(sessionId);
        when(cartRepository.findBySessionIdAndStatusOrderByCreatedAtDesc(sessionId, Cart.CartStatus.ACTIVE))
                .thenReturn(Arrays.asList(testCart));

        // Act
        int result = cartService.getCartItemCount(httpSession);

        // Assert
        assertEquals(0, result, "Empty cart should have 0 items");
        verify(cartRepository, times(1)).findBySessionIdAndStatusOrderByCreatedAtDesc(sessionId, Cart.CartStatus.ACTIVE);
    }

    @Test
    @DisplayName("Should mark cart as converted to order")
    void testMarkCartAsConverted() {
        // Arrange
        when(cartRepository.save(any(Cart.class))).thenReturn(testCart);

        // Act
        cartService.markCartAsConverted(testCart);

        // Assert
        assertEquals(Cart.CartStatus.CONVERTED_TO_ORDER, testCart.getStatus());
        verify(cartRepository, times(1)).save(testCart);
    }

    @Test
    @DisplayName("Should associate cart with customer email")
    void testAssociateCartWithCustomer() {
        // Arrange
        String sessionId = "test-session";
        String customerEmail = "customer@example.com";
        when(httpSession.getId()).thenReturn(sessionId);
        when(cartRepository.findBySessionIdAndStatusOrderByCreatedAtDesc(sessionId, Cart.CartStatus.ACTIVE))
                .thenReturn(Arrays.asList(testCart));
        when(cartRepository.save(any(Cart.class))).thenReturn(testCart);

        // Act
        Cart result = cartService.associateCartWithCustomer(httpSession, customerEmail);

        // Assert
        assertNotNull(result, "Cart should be returned");
        assertEquals(customerEmail, testCart.getCustomerEmail());
        verify(cartRepository, times(2)).save(any(Cart.class)); // Once for get/create, once for associate
    }
}
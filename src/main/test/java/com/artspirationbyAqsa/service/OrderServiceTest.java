package com.artspirationbyaqsa.service;

import com.artspirationbyaqsa.model.Order;
import com.artspirationbyaqsa.model.Product;
import com.artspirationbyaqsa.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Unit tests for OrderService
 * Tests order processing and business logic
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Order Service Tests")
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private OrderService orderService;

    private Order testOrder;
    private Product testProduct;

    @BeforeEach
    void setUp() {
        // Create test product
        testProduct = new Product();
        testProduct.setId(1L);
        testProduct.setTitle("Test Calligraphy Piece");
        testProduct.setPrice(new BigDecimal("150.00"));
        testProduct.setCategory(Product.ProductCategory.CALLIGRAPHY);
        testProduct.setIsAvailable(true);

        // Create test order
        testOrder = new Order();
        testOrder.setId(1L);
        testOrder.setCustomerName("John Doe");
        testOrder.setCustomerEmail("john.doe@example.com");
        testOrder.setCustomerPhone("(555) 123-4567");
        testOrder.setProduct(testProduct);
        testOrder.setQuantity(1);
        testOrder.setTotalAmount(new BigDecimal("150.00"));
        testOrder.setShippingAddress("123 Main St, Chicago, IL 60601");
        testOrder.setStatus(Order.OrderStatus.PENDING);
    }

    @Test
    @DisplayName("Should save valid order successfully")
    void testSave_ValidOrder() {
        // Arrange
        when(orderRepository.save(any(Order.class))).thenReturn(testOrder);

        // Act
        Order result = orderService.save(testOrder);

        // Assert
        assertNotNull(result, "Saved order should not be null");
        assertEquals("John Doe", result.getCustomerName());
        assertEquals("john.doe@example.com", result.getCustomerEmail());
        assertEquals(Order.OrderStatus.PENDING, result.getStatus());
        assertEquals(new BigDecimal("150.00"), result.getTotalAmount());
        verify(orderRepository, times(1)).save(testOrder);
    }

    @Test
    @DisplayName("Should reject order with null customer name")
    void testSave_InvalidOrder_NullCustomerName() {
        // Arrange
        Order invalidOrder = new Order();
        invalidOrder.setCustomerEmail("test@example.com");
        invalidOrder.setProduct(testProduct);
        invalidOrder.setQuantity(1);
        invalidOrder.setShippingAddress("123 Test St");

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> orderService.save(invalidOrder),
                "Should throw exception for null customer name"
        );

        assertEquals("Customer name is required", exception.getMessage());
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    @DisplayName("Should reject order with null product")
    void testSave_InvalidOrder_NullProduct() {
        // Arrange
        Order invalidOrder = new Order();
        invalidOrder.setCustomerName("Test Customer");
        invalidOrder.setCustomerEmail("test@example.com");
        invalidOrder.setQuantity(1);
        invalidOrder.setShippingAddress("123 Test St");
        // Product is null

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> orderService.save(invalidOrder),
                "Should throw exception for null product"
        );

        assertEquals("Product is required", exception.getMessage());
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    @DisplayName("Should reject order with invalid quantity")
    void testSave_InvalidOrder_InvalidQuantity() {
        // Arrange
        Order invalidOrder = new Order();
        invalidOrder.setCustomerName("Test Customer");
        invalidOrder.setCustomerEmail("test@example.com");
        invalidOrder.setProduct(testProduct);
        invalidOrder.setQuantity(0); // Invalid quantity
        invalidOrder.setShippingAddress("123 Test St");

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> orderService.save(invalidOrder),
                "Should throw exception for invalid quantity"
        );

        assertEquals("Quantity must be at least 1", exception.getMessage());
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    @DisplayName("Should find order by ID successfully")
    void testFindById_Success() {
        // Arrange
        when(orderRepository.findById(1L)).thenReturn(Optional.of(testOrder));

        // Act
        Optional<Order> result = orderService.findById(1L);

        // Assert
        assertTrue(result.isPresent(), "Order should be found");
        assertEquals("John Doe", result.get().getCustomerName());
        assertEquals(Order.OrderStatus.PENDING, result.get().getStatus());
        verify(orderRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Should update order status successfully")
    void testUpdateStatus() {
        // Arrange
        when(orderRepository.findById(1L)).thenReturn(Optional.of(testOrder));
        when(orderRepository.save(any(Order.class))).thenReturn(testOrder);

        // Act
        Order result = orderService.updateStatus(1L, Order.OrderStatus.CONFIRMED);

        // Assert
        assertNotNull(result, "Updated order should not be null");
        assertEquals(Order.OrderStatus.CONFIRMED, testOrder.getStatus());
        verify(orderRepository, times(1)).findById(1L);
        verify(orderRepository, times(1)).save(testOrder);
    }

    @Test
    @DisplayName("Should throw exception when updating non-existent order")
    void testUpdateStatus_OrderNotFound() {
        // Arrange
        when(orderRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> orderService.updateStatus(999L, Order.OrderStatus.CONFIRMED),
                "Should throw exception for non-existent order"
        );

        assertEquals("Order not found", exception.getMessage());
        verify(orderRepository, times(1)).findById(999L);
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    @DisplayName("Should search orders with query")
    void testSearchOrders() {
        // Arrange
        String searchQuery = "john";
        Pageable pageable = PageRequest.of(0, 10);
        Page<Order> expectedPage = new PageImpl<>(Arrays.asList(testOrder));

        when(orderRepository.searchOrders(eq(searchQuery), eq(null), eq(null), eq(null), eq(pageable)))
                .thenReturn(expectedPage);

        // Act
        Page<Order> result = orderService.searchOrders(searchQuery, null, null, null, pageable);

        // Assert
        assertNotNull(result, "Search results should not be null");
        assertEquals(1, result.getContent().size(), "Should return 1 matching order");
        assertEquals("John Doe", result.getContent().get(0).getCustomerName());
        verify(orderRepository, times(1)).searchOrders(searchQuery, null, null, null, pageable);
    }

    @Test
    @DisplayName("Should find orders by status")
    void testFindByStatus() {
        // Arrange
        Order.OrderStatus status = Order.OrderStatus.PENDING;
        when(orderRepository.findByStatusOrderByCreatedAtDesc(status))
                .thenReturn(Arrays.asList(testOrder));

        // Act
        List<Order> result = orderService.findByStatus(status);

        // Assert
        assertNotNull(result, "Result should not be null");
        assertEquals(1, result.size(), "Should return 1 pending order");
        assertEquals(status, result.get(0).getStatus());
        verify(orderRepository, times(1)).findByStatusOrderByCreatedAtDesc(status);
    }

    @Test
    @DisplayName("Should count orders by status")
    void testCountByStatus() {
        // Arrange
        Order.OrderStatus status = Order.OrderStatus.PENDING;
        when(orderRepository.countByStatus(status)).thenReturn(5L);

        // Act
        long result = orderService.countByStatus(status);

        // Assert
        assertEquals(5L, result, "Should return correct count for status");
        verify(orderRepository, times(1)).countByStatus(status);
    }

    @Test
    @DisplayName("Should calculate total revenue correctly")
    void testCalculateTotalRevenue() {
        // Arrange
        LocalDateTime startDate = LocalDateTime.now().minusDays(30);
        LocalDateTime endDate = LocalDateTime.now();
        BigDecimal expectedRevenue = new BigDecimal("1500.00");

        when(orderRepository.calculateTotalRevenue(startDate, endDate))
                .thenReturn(expectedRevenue);

        // Act
        BigDecimal result = orderService.calculateTotalRevenue(startDate, endDate);

        // Assert
        assertEquals(expectedRevenue, result, "Should return correct total revenue");
        verify(orderRepository, times(1)).calculateTotalRevenue(startDate, endDate);
    }
}
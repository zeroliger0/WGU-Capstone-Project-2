package com.artspirationbyaqsa.service;

import com.artspirationbyaqsa.model.Product;
import com.artspirationbyaqsa.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Unit tests for ProductService demonstrating testing methodology
 */
@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    private Product testProduct;
    private List<Product> testProducts;

    @BeforeEach
    void setUp() {
        // Test data setup
        testProduct = new Product();
        testProduct.setId(1L);
        testProduct.setTitle("Test Calligraphy");
        testProduct.setDescription("Beautiful Arabic calligraphy piece");
        testProduct.setPrice(new BigDecimal("150.00"));
        testProduct.setImageUrl("https://example.com/image.jpg");
        testProduct.setCategory(Product.ProductCategory.CALLIGRAPHY);
        testProduct.setIsAvailable(true);

        Product product2 = new Product();
        product2.setId(2L);
        product2.setTitle("Test Painting");
        product2.setDescription("Abstract painting");
        product2.setPrice(new BigDecimal("200.00"));
        product2.setImageUrl("https://example.com/image2.jpg");
        product2.setCategory(Product.ProductCategory.PAINTING);
        product2.setIsAvailable(true);

        testProducts = Arrays.asList(testProduct, product2);
    }

    @Test
    void testFindById_Success() {
        // Arrange
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));

        // Act
        Optional<Product> result = productService.findById(1L);

        // Assert
        assertTrue(result.isPresent());
        assertEquals("Test Calligraphy", result.get().getTitle());
        assertEquals(Product.ProductCategory.CALLIGRAPHY, result.get().getCategory());
        verify(productRepository, times(1)).findById(1L);
    }

    @Test
    void testFindById_NotFound() {
        // Arrange
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        // Act
        Optional<Product> result = productService.findById(999L);

        // Assert
        assertFalse(result.isPresent());
        verify(productRepository, times(1)).findById(999L);
    }

    @Test
    void testSave_ValidProduct() {
        // Arrange
        Product newProduct = new Product();
        newProduct.setTitle("New Product");
        newProduct.setDescription("New product description");
        newProduct.setPrice(new BigDecimal("100.00"));
        newProduct.setImageUrl("https://example.com/new.jpg");
        newProduct.setCategory(Product.ProductCategory.CUSTOM);

        when(productRepository.save(any(Product.class))).thenReturn(newProduct);

        // Act
        Product result = productService.save(newProduct);

        // Assert
        assertNotNull(result);
        assertEquals("New Product", result.getTitle());
        verify(productRepository, times(1)).save(newProduct);
    }

    @Test
    void testSave_InvalidProduct_NullTitle() {
        // Arrange
        Product invalidProduct = new Product();
        invalidProduct.setDescription("Description");
        invalidProduct.setPrice(new BigDecimal("100.00"));
        invalidProduct.setCategory(Product.ProductCategory.CUSTOM);

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> productService.save(invalidProduct)
        );

        assertEquals("Product title is required", exception.getMessage());
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void testSave_InvalidProduct_InvalidPrice() {
        // Arrange
        Product invalidProduct = new Product();
        invalidProduct.setTitle("Valid Title");
        invalidProduct.setDescription("Description");
        invalidProduct.setPrice(BigDecimal.ZERO);
        invalidProduct.setCategory(Product.ProductCategory.CUSTOM);

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> productService.save(invalidProduct)
        );

        assertEquals("Product price must be greater than 0", exception.getMessage());
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void testSearch_WithQuery() {
        // Arrange
        String searchQuery = "calligraphy";
        Pageable pageable = PageRequest.of(0, 10);
        Page<Product> expectedPage = new PageImpl<>(Arrays.asList(testProduct));

        when(productRepository.searchProducts(eq(searchQuery), eq(null), eq(null), eq(null), eq(null), eq(pageable)))
                .thenReturn(expectedPage);

        // Act
        Page<Product> result = productService.search(searchQuery, pageable);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals("Test Calligraphy", result.getContent().get(0).getTitle());
        verify(productRepository, times(1)).searchProducts(searchQuery, null, null, null, null, pageable);
    }

    @Test
    void testSearchProducts_WithFilters() {
        // Arrange
        String query = "art";
        Product.ProductCategory category = Product.ProductCategory.CALLIGRAPHY;
        BigDecimal minPrice = new BigDecimal("100.00");
        BigDecimal maxPrice = new BigDecimal("200.00");
        Boolean available = true;
        Pageable pageable = PageRequest.of(0, 10);

        Page<Product> expectedPage = new PageImpl<>(Arrays.asList(testProduct));

        when(productRepository.searchProducts(query, category, minPrice, maxPrice, available, pageable))
                .thenReturn(expectedPage);

        // Act
        Page<Product> result = productService.searchProducts(query, category, minPrice, maxPrice, available, pageable);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        verify(productRepository, times(1)).searchProducts(query, category, minPrice, maxPrice, available, pageable);
    }

    @Test
    void testFindByCategory() {
        // Arrange
        Product.ProductCategory category = Product.ProductCategory.CALLIGRAPHY;
        when(productRepository.findByCategoryAndIsAvailableTrue(category))
                .thenReturn(Arrays.asList(testProduct));

        // Act
        List<Product> result = productService.findByCategory(category);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(category, result.get(0).getCategory());
        verify(productRepository, times(1)).findByCategoryAndIsAvailableTrue(category);
    }

    @Test
    void testFindFeaturedProducts() {
        // Arrange
        when(productRepository.findTop6ByIsAvailableTrueOrderByCreatedAtDesc())
                .thenReturn(testProducts);

        // Act
        List<Product> result = productService.findFeaturedProducts();

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(productRepository, times(1)).findTop6ByIsAvailableTrueOrderByCreatedAtDesc();
    }

    @Test
    void testFindAll() {
        // Arrange
        when(productRepository.findAll()).thenReturn(testProducts);

        // Act
        List<Product> result = productService.findAll();

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(productRepository, times(1)).findAll();
    }

    @Test
    void testDeleteById() {
        // Arrange
        Long productId = 1L;
        doNothing().when(productRepository).deleteById(productId);

        // Act
        productService.deleteById(productId);

        // Assert
        verify(productRepository, times(1)).deleteById(productId);
    }

    @Test
    void testCount() {
        // Arrange
        when(productRepository.count()).thenReturn(5L);

        // Act
        long result = productService.count();

        // Assert
        assertEquals(5L, result);
        verify(productRepository, times(1)).count();
    }

    @Test
    void testCountAvailableProducts() {
        // Arrange
        when(productRepository.countByIsAvailableTrue()).thenReturn(3L);

        // Act
        long result = productService.countAvailableProducts();

        // Assert
        assertEquals(3L, result);
        verify(productRepository, times(1)).countByIsAvailableTrue();
    }

    @Test
    void testCountByCategory() {
        // Arrange
        Product.ProductCategory category = Product.ProductCategory.PAINTING;
        when(productRepository.countByCategory(category)).thenReturn(2L);

        // Act
        long result = productService.countByCategory(category);

        // Assert
        assertEquals(2L, result);
        verify(productRepository, times(1)).countByCategory(category);
    }
}
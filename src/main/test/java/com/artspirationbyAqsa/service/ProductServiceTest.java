package com.artspirationbyaqsa.service;

import com.artspirationbyaqsa.model.Product;
import com.artspirationbyaqsa.repository.ProductRepository;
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
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Unit tests for ProductService
 * Tests core business logic for product management
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Product Service Tests")
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    private Product testProduct;
    private List<Product> testProducts;

    @BeforeEach
    void setUp() {
        // Create test product
        testProduct = new Product();
        testProduct.setId(1L);
        testProduct.setTitle("Test Arabic Calligraphy");
        testProduct.setDescription("Beautiful hand-written Arabic calligraphy piece for testing");
        testProduct.setPrice(new BigDecimal("150.00"));
        testProduct.setImageUrl("https://example.com/test-image.jpg");
        testProduct.setCategory(Product.ProductCategory.CALLIGRAPHY);
        testProduct.setIsAvailable(true);
        testProduct.setDimensions("16x20 inches");
        testProduct.setMaterials("Ink on premium paper");

        // Create second test product
        Product product2 = new Product();
        product2.setId(2L);
        product2.setTitle("Test Abstract Painting");
        product2.setDescription("Vibrant abstract painting for testing");
        product2.setPrice(new BigDecimal("300.00"));
        product2.setImageUrl("https://example.com/test-painting.jpg");
        product2.setCategory(Product.ProductCategory.PAINTING);
        product2.setIsAvailable(true);

        testProducts = Arrays.asList(testProduct, product2);
    }

    @Test
    @DisplayName("Should find product by ID successfully")
    void testFindById_Success() {
        // Arrange
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));

        // Act
        Optional<Product> result = productService.findById(1L);

        // Assert
        assertTrue(result.isPresent(), "Product should be found");
        assertEquals("Test Arabic Calligraphy", result.get().getTitle());
        assertEquals(Product.ProductCategory.CALLIGRAPHY, result.get().getCategory());
        assertEquals(new BigDecimal("150.00"), result.get().getPrice());
        verify(productRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Should return empty when product not found")
    void testFindById_NotFound() {
        // Arrange
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        // Act
        Optional<Product> result = productService.findById(999L);

        // Assert
        assertFalse(result.isPresent(), "Product should not be found");
        verify(productRepository, times(1)).findById(999L);
    }

    @Test
    @DisplayName("Should save valid product successfully")
    void testSave_ValidProduct() {
        // Arrange
        Product newProduct = new Product();
        newProduct.setTitle("New Test Product");
        newProduct.setDescription("This is a new test product with valid data");
        newProduct.setPrice(new BigDecimal("200.00"));
        newProduct.setImageUrl("https://example.com/new-product.jpg");
        newProduct.setCategory(Product.ProductCategory.CUSTOM);
        newProduct.setIsAvailable(true);

        when(productRepository.save(any(Product.class))).thenReturn(newProduct);

        // Act
        Product result = productService.save(newProduct);

        // Assert
        assertNotNull(result, "Saved product should not be null");
        assertEquals("New Test Product", result.getTitle());
        assertEquals(Product.ProductCategory.CUSTOM, result.getCategory());
        assertTrue(result.getIsAvailable());
        verify(productRepository, times(1)).save(newProduct);
    }

    @Test
    @DisplayName("Should get featured products for homepage")
    void testFindFeaturedPublic() {
        // Arrange
        Page<Product> mockPage = new PageImpl<>(testProducts);
        when(productRepository.findByCategoryNotOrderByCreatedAtDesc(
                eq(Product.ProductCategory.CUSTOM), any(Pageable.class)))
                .thenReturn(mockPage);

        // Act
        List<Product> result = productService.findFeaturedPublic(6);

        // Assert
        assertNotNull(result, "Featured products should not be null");
        assertEquals(2, result.size(), "Should return 2 featured products");
        assertEquals("Test Arabic Calligraphy", result.get(0).getTitle());
        verify(productRepository, times(1)).findByCategoryNotOrderByCreatedAtDesc(
                eq(Product.ProductCategory.CUSTOM), any(Pageable.class));
    }

    @Test
    @DisplayName("Should search products with filters")
    void testSearchProductsPublic() {
        // Arrange
        String searchQuery = "calligraphy";
        Product.ProductCategory category = Product.ProductCategory.CALLIGRAPHY;
        BigDecimal minPrice = new BigDecimal("100.00");
        BigDecimal maxPrice = new BigDecimal("200.00");
        Boolean available = true;
        Pageable pageable = PageRequest.of(0, 10);

        Page<Product> expectedPage = new PageImpl<>(Arrays.asList(testProduct));

        when(productRepository.searchPublic(
                eq(searchQuery), eq(category), eq(minPrice), eq(maxPrice),
                eq(available), eq(Product.ProductCategory.CUSTOM), eq(pageable)))
                .thenReturn(expectedPage);

        // Act
        Page<Product> result = productService.searchProductsPublic(
                searchQuery, category, minPrice, maxPrice, available, pageable);

        // Assert
        assertNotNull(result, "Search results should not be null");
        assertEquals(1, result.getContent().size(), "Should return 1 matching product");
        assertEquals("Test Arabic Calligraphy", result.getContent().get(0).getTitle());
        verify(productRepository, times(1)).searchPublic(
                searchQuery, category, minPrice, maxPrice, available,
                Product.ProductCategory.CUSTOM, pageable);
    }

    @Test
    @DisplayName("Should count products correctly")
    void testCount() {
        // Arrange
        when(productRepository.count()).thenReturn(8L);

        // Act
        long result = productService.count();

        // Assert
        assertEquals(8L, result, "Should return correct product count");
        verify(productRepository, times(1)).count();
    }

    @Test
    @DisplayName("Should count products by category")
    void testCountByCategory() {
        // Arrange
        Product.ProductCategory category = Product.ProductCategory.CALLIGRAPHY;
        when(productRepository.countByCategory(category)).thenReturn(3L);

        // Act
        long result = productService.countByCategory(category);

        // Assert
        assertEquals(3L, result, "Should return correct count for category");
        verify(productRepository, times(1)).countByCategory(category);
    }

    @Test
    @DisplayName("Should delete product by ID")
    void testDeleteById() {
        // Arrange
        Long productId = 1L;
        doNothing().when(productRepository).deleteById(productId);

        // Act
        productService.deleteById(productId);

        // Assert
        verify(productRepository, times(1)).deleteById(productId);
    }
}
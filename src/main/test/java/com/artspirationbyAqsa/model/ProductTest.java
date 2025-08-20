package com.artspirationbyaqsa.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Product model
 * Tests product business logic and Google Drive URL conversion
 */
@DisplayName("Product Model Tests")
class ProductTest {

    private Product product;

    @BeforeEach
    void setUp() {
        product = new Product();
        product.setTitle("Test Arabic Calligraphy");
        product.setDescription("Beautiful hand-written Arabic calligraphy piece");
        product.setPrice(new BigDecimal("150.00"));
        product.setCategory(Product.ProductCategory.CALLIGRAPHY);
        product.setIsAvailable(true);
        product.setDimensions("16x20 inches");
        product.setMaterials("Ink on premium paper");
    }

    @Test
    @DisplayName("Should create product with constructor")
    void testProductConstructor() {
        // Act
        Product newProduct = new Product(
                "Test Product",
                "Test Description",
                new BigDecimal("200.00"),
                "https://example.com/image.jpg",
                Product.ProductCategory.PAINTING
        );

        // Assert
        assertEquals("Test Product", newProduct.getTitle());
        assertEquals("Test Description", newProduct.getDescription());
        assertEquals(new BigDecimal("200.00"), newProduct.getPrice());
        assertEquals("https://example.com/image.jpg", newProduct.getImageUrl());
        assertEquals(Product.ProductCategory.PAINTING, newProduct.getCategory());
        assertTrue(newProduct.getIsAvailable(), "New product should be available by default");
    }

    @Test
    @DisplayName("Should convert Google Drive URL to direct image URL")
    void testSetImageUrl_GoogleDriveConversion() {
        // Arrange
        String googleDriveUrl = "https://drive.google.com/file/d/1BxiMVs0XRA5nFMdKvBdBZjgmUUqptlbs74OgvE2upms/view?usp=sharing";

        // Act
        product.setImageUrl(googleDriveUrl);

        // Assert
        String result = product.getImageUrl();
        assertTrue(result.contains("drive.google.com/thumbnail"),
                "Google Drive URL should be converted to thumbnail URL");
        assertTrue(result.contains("id=1BxiMVs0XRA5nFMdKvBdBZjgmUUqptlbs74OgvE2upms"),
                "Should contain the correct file ID");
    }

    @Test
    @DisplayName("Should keep regular URLs unchanged")
    void testSetImageUrl_RegularUrl() {
        // Arrange
        String regularUrl = "https://example.com/image.jpg";

        // Act
        product.setImageUrl(regularUrl);

        // Assert
        assertEquals(regularUrl, product.getImageUrl(),
                "Regular URLs should remain unchanged");
    }

    @Test
    @DisplayName("Should provide fallback for null image URL")
    void testGetDisplayImageUrl_NullUrl() {
        // Arrange
        product.setImageUrl(null);

        // Act
        String result = product.getDisplayImageUrl();

        // Assert
        assertEquals("/images/no-image.png", result,
                "Should provide fallback image for null URL");
    }

    @Test
    @DisplayName("Should provide fallback for empty image URL")
    void testGetDisplayImageUrl_EmptyUrl() {
        // Arrange
        product.setImageUrl("");

        // Act
        String result = product.getDisplayImageUrl();

        // Assert
        assertEquals("/images/no-image.png", result,
                "Should provide fallback image for empty URL");
    }

    @Test
    @DisplayName("Should return actual URL for valid image URL")
    void testGetDisplayImageUrl_ValidUrl() {
        // Arrange
        String validUrl = "https://example.com/valid-image.jpg";
        product.setImageUrl(validUrl);

        // Act
        String result = product.getDisplayImageUrl();

        // Assert
        assertEquals(validUrl, result, "Should return actual URL for valid image");
    }

    @Test
    @DisplayName("Should have correct default availability")
    void testDefaultAvailability() {
        // Arrange
        Product newProduct = new Product();

        // Assert
        assertTrue(newProduct.getIsAvailable(), "New product should be available by default");
    }

    @Test
    @DisplayName("Should handle all product categories")
    void testProductCategories() {
        // Test Calligraphy
        product.setCategory(Product.ProductCategory.CALLIGRAPHY);
        assertEquals(Product.ProductCategory.CALLIGRAPHY, product.getCategory());

        // Test Painting
        product.setCategory(Product.ProductCategory.PAINTING);
        assertEquals(Product.ProductCategory.PAINTING, product.getCategory());

        // Test Custom
        product.setCategory(Product.ProductCategory.CUSTOM);
        assertEquals(Product.ProductCategory.CUSTOM, product.getCategory());
    }

    @Test
    @DisplayName("Should handle price precision correctly")
    void testPricePrecision() {
        // Test various price formats
        product.setPrice(new BigDecimal("99.99"));
        assertEquals(new BigDecimal("99.99"), product.getPrice());

        product.setPrice(new BigDecimal("100.00"));
        assertEquals(new BigDecimal("100.00"), product.getPrice());

        product.setPrice(new BigDecimal("1000.50"));
        assertEquals(new BigDecimal("1000.50"), product.getPrice());
    }
}
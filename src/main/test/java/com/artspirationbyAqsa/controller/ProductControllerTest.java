package com.artspirationbyaqsa.controller;

import com.artspirationbyaqsa.model.Product;
import com.artspirationbyaqsa.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for ProductController demonstrating web layer testing
 */
@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductService productService;

    private Product testProduct;

    @BeforeEach
    void setUp() {
        testProduct = new Product();
        testProduct.setId(1L);
        testProduct.setTitle("Test Calligraphy");
        testProduct.setDescription("Beautiful Arabic calligraphy piece");
        testProduct.setPrice(new BigDecimal("150.00"));
        testProduct.setImageUrl("https://example.com/image.jpg");
        testProduct.setCategory(Product.ProductCategory.CALLIGRAPHY);
        testProduct.setIsAvailable(true);
        testProduct.setDimensions("16x20 inches");
        testProduct.setMaterials("Ink on paper");
    }

    @Test
    void testGalleryPage_Success() throws Exception {
        // Arrange
        Page<Product> productPage = new PageImpl<>(Arrays.asList(testProduct));
        when(productService.searchProducts(any(), any(), any(), any(), any(), any()))
                .thenReturn(productPage);

        // Act & Assert
        mockMvc.perform(get("/products/gallery"))
                .andExpect(status().isOk())
                .andExpect(view().name("products/gallery"))
                .andExpect(model().attributeExists("products"))
                .andExpect(model().attributeExists("categories"))
                .andExpect(model().attribute("pageTitle", "Art Gallery - Artspiration by Aqsa"));
    }

    @Test
    void testGalleryPage_WithSearchQuery() throws Exception {
        // Arrange
        String searchQuery = "calligraphy";
        Page<Product> productPage = new PageImpl<>(Arrays.asList(testProduct));
        when(productService.searchProducts(eq(searchQuery), any(), any(), any(), any(), any()))
                .thenReturn(productPage);

        // Act & Assert
        mockMvc.perform(get("/products/gallery")
                        .param("query", searchQuery))
                .andExpect(status().isOk())
                .andExpect(view().name("products/gallery"))
                .andExpect(model().attribute("query", searchQuery))
                .andExpect(model().attributeExists("products"));
    }

    @Test
    void testGalleryPage_WithFilters() throws Exception {
        // Arrange
        Page<Product> productPage = new PageImpl<>(Arrays.asList(testProduct));
        when(productService.searchProducts(any(), eq(Product.ProductCategory.CALLIGRAPHY),
                eq(new BigDecimal("100")), eq(new BigDecimal("200")), eq(true), any()))
                .thenReturn(productPage);

        // Act & Assert
        mockMvc.perform(get("/products/gallery")
                        .param("category", "CALLIGRAPHY")
                        .param("minPrice", "100")
                        .param("maxPrice", "200")
                        .param("available", "true"))
                .andExpect(status().isOk())
                .andExpected(view().name("products/gallery"))
                .andExpect(model().attribute("category", Product.ProductCategory.CALLIGRAPHY))
                .andExpect(model().attribute("minPrice", new BigDecimal("100")))
                .andExpect(model().attribute("maxPrice", new BigDecimal("200")))
                .andExpect(model().attribute("available", true));
    }

    @Test
    void testProductDetails_Success() throws Exception {
        // Arrange
        when(productService.findById(1L)).thenReturn(Optional.of(testProduct));

        // Act & Assert
        mockMvc.perform(get("/products/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("products/details"))
                .andExpect(model().attributeExists("product"))
                .andExpect(model().attribute("pageTitle", "Test Calligraphy - Artspiration by Aqsa"));
    }

    @Test
    void testProductDetails_NotFound() throws Exception {
        // Arrange
        when(productService.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        mockMvc.perform(get("/products/999"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/products/gallery"));
    }

    @Test
    void testProductsByCategory_Success() throws Exception {
        // Arrange
        Product.ProductCategory category = Product.ProductCategory.CALLIGRAPHY;
        when(productService.findByCategory(category)).thenReturn(Arrays.asList(testProduct));

        // Act & Assert
        mockMvc.perform(get("/products/category/CALLIGRAPHY"))
                .andExpect(status().isOk())
                .andExpect(view().name("products/category"))
                .andExpect(model().attributeExists("products"))
                .andExpect(model().attribute("category", category))
                .andExpect(model().attribute("pageTitle", "CALLIGRAPHY - Artspiration by Aqsa"));
    }

    @Test
    void testGalleryPage_Pagination() throws Exception {
        // Arrange
        Page<Product> productPage = new PageImpl<>(Arrays.asList(testProduct),
                PageRequest.of(1, 12), 25); // Page 1, size 12, total 25
        when(productService.searchProducts(any(), any(), any(), any(), any(), any()))
                .thenReturn(productPage);

        // Act & Assert
        mockMvc.perform(get("/products/gallery")
                        .param("page", "1")
                        .param("size", "12"))
                .andExpect(status().isOk())
                .andExpect(view().name("products/gallery"))
                .andExpect(model().attributeExists("products"));
    }

    @Test
    void testGalleryPage_EmptyResults() throws Exception {
        // Arrange
        Page<Product> emptyPage = new PageImpl<>(Arrays.asList());
        when(productService.searchProducts(any(), any(), any(), any(), any(), any()))
                .thenReturn(emptyPage);

        // Act & Assert
        mockMvc.perform(get("/products/gallery")
                        .param("query", "nonexistent"))
                .andExpect(status().isOk())
                .andExpect(view().name("products/gallery"))
                .andExpect(model().attribute("query", "nonexistent"));
    }
}
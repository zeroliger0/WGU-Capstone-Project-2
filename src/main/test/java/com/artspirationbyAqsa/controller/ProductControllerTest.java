package com.artspirationbyaqsa.controller;

import com.artspirationbyaqsa.ArtspirationByAqsaApplication;
import com.artspirationbyaqsa.model.Product;
import com.artspirationbyaqsa.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for ProductController
 * Tests web layer functionality
 */
@SpringBootTest(classes = ArtspirationByAqsaApplication.class)
@AutoConfigureWebMvc
@ActiveProfiles("test")
@DisplayName("Product Controller Tests")
class ProductControllerTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    private MockMvc mockMvc;

    @MockBean
    private ProductService productService;

    private Product testProduct;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();

        testProduct = new Product();
        testProduct.setId(1L);
        testProduct.setTitle("Test Arabic Calligraphy");
        testProduct.setDescription("Beautiful hand-written Arabic calligraphy piece");
        testProduct.setPrice(new BigDecimal("150.00"));
        testProduct.setImageUrl("https://example.com/image.jpg");
        testProduct.setCategory(Product.ProductCategory.CALLIGRAPHY);
        testProduct.setIsAvailable(true);
        testProduct.setDimensions("16x20 inches");
        testProduct.setMaterials("Ink on paper");
    }

    @Test
    @DisplayName("Should display gallery page successfully")
    void testGalleryPage_Success() throws Exception {
        // Arrange
        Page<Product> productPage = new PageImpl<>(Arrays.asList(testProduct));
        when(productService.findPublic(any())).thenReturn(productPage);

        // Act & Assert
        mockMvc.perform(get("/products/gallery"))
                .andExpect(status().isOk())
                .andExpect(view().name("products/gallery"))
                .andExpect(model().attributeExists("products"))
                .andExpect(model().attributeExists("categories"));
    }

    @Test
    @DisplayName("Should handle gallery search with query")
    void testGalleryPage_WithSearchQuery() throws Exception {
        // Arrange
        String searchQuery = "calligraphy";
        Page<Product> productPage = new PageImpl<>(Arrays.asList(testProduct));
        when(productService.searchProductsPublic(eq(searchQuery), any(), any(), any(), any(), any()))
                .thenReturn(productPage);

        // Act & Assert
        mockMvc.perform(get("/products/gallery")
                        .param("q", searchQuery))
                .andExpect(status().isOk())
                .andExpect(view().name("products/gallery"))
                .andExpect(model().attribute("q", searchQuery))
                .andExpect(model().attributeExists("products"));
    }

    @Test
    @DisplayName("Should display product details successfully")
    void testProductDetails_Success() throws Exception {
        // Arrange
        when(productService.findById(1L)).thenReturn(Optional.of(testProduct));

        // Act & Assert
        mockMvc.perform(get("/products/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("product-view"))
                .andExpect(model().attributeExists("product"))
                .andExpect(model().attribute("product", testProduct));
    }

    @Test
    @DisplayName("Should redirect when product not found")
    void testProductDetails_NotFound() throws Exception {
        // Arrange
        when(productService.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        mockMvc.perform(get("/products/999"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/products/gallery"));
    }

    @Test
    @DisplayName("Should handle gallery with category filter")
    void testGalleryPage_WithCategoryFilter() throws Exception {
        // Arrange
        Page<Product> productPage = new PageImpl<>(Arrays.asList(testProduct));
        when(productService.searchProductsPublic(any(), eq(Product.ProductCategory.CALLIGRAPHY), any(), any(), any(), any()))
                .thenReturn(productPage);

        // Act & Assert
        mockMvc.perform(get("/products/gallery")
                        .param("category", "CALLIGRAPHY"))
                .andExpect(status().isOk())
                .andExpect(view().name("products/gallery"))
                .andExpect(model().attribute("category", Product.ProductCategory.CALLIGRAPHY));
    }

    @Test
    @DisplayName("Should handle gallery with price filters")
    void testGalleryPage_WithPriceFilters() throws Exception {
        // Arrange
        Page<Product> productPage = new PageImpl<>(Arrays.asList(testProduct));
        when(productService.searchProductsPublic(any(), any(), eq(new BigDecimal("100")), eq(new BigDecimal("200")), any(), any()))
                .thenReturn(productPage);

        // Act & Assert
        mockMvc.perform(get("/products/gallery")
                        .param("minPrice", "100")
                        .param("maxPrice", "200"))
                .andExpect(status().isOk())
                .andExpect(view().name("products/gallery"))
                .andExpect(model().attribute("minPrice", new BigDecimal("100")))
                .andExpect(model().attribute("maxPrice", new BigDecimal("200")));
    }

    @Test
    @DisplayName("Should handle gallery pagination")
    void testGalleryPage_WithPagination() throws Exception {
        // Arrange
        Page<Product> productPage = new PageImpl<>(Arrays.asList(testProduct));
        when(productService.findPublic(any())).thenReturn(productPage);

        // Act & Assert
        mockMvc.perform(get("/products/gallery")
                        .param("page", "1")
                        .param("size", "12"))
                .andExpect(status().isOk())
                .andExpect(view().name("products/gallery"));
    }
}
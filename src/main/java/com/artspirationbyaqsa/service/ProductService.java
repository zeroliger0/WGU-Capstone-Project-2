package com.artspirationbyaqsa.service;

import com.artspirationbyaqsa.model.Product;
import com.artspirationbyaqsa.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Product service extending BaseService (Inheritance)
 * Demonstrates polymorphism through search method implementation
 */
@Service
public class ProductService extends BaseService<Product> {

    private final ProductRepository productRepository;

    @Autowired
    public ProductService(ProductRepository productRepository) {
        super(productRepository);
        this.productRepository = productRepository;
    }

    public Page<Product> findPage(Pageable pageable) {
        return productRepository.findAll(pageable);
    }

    // Polymorphic implementation of search method
    @Override
    public Page<Product> search(String query, Pageable pageable) {
        return productRepository.searchProducts(query, null, null, null, null, pageable);
    }

    // Advanced search with multiple criteria
    public Page<Product> searchProducts(String query, Product.ProductCategory category,
                                        BigDecimal minPrice, BigDecimal maxPrice,
                                        Boolean available, Pageable pageable) {
        return productRepository.searchProducts(query, category, minPrice, maxPrice, available, pageable);
    }

    public List<Product> findByCategory(Product.ProductCategory category) {
        return productRepository.findByCategoryAndIsAvailableTrue(category);
    }

    public List<Product> findFeaturedProducts() {
        return productRepository.findTop6ByIsAvailableTrueOrderByCreatedAtDesc();
    }

    public List<Product> findAvailableProducts() {
        return productRepository.findByIsAvailableTrueOrderByCreatedAtDesc();
    }

    // Override validation with product-specific rules
    @Override
    protected void validate(Product product) {
        super.validate(product);

        if (product.getTitle() == null || product.getTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("Product title is required");
        }

        if (product.getPrice() == null || product.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Product price must be greater than 0");
        }

        if (product.getCategory() == null) {
            throw new IllegalArgumentException("Product category is required");
        }
    }

    public long countAvailableProducts() {
        return productRepository.countByIsAvailableTrue();
    }

    public long countByCategory(Product.ProductCategory category) {
        return productRepository.countByCategory(category);
    }
}
package com.artspirationbyaqsa.service;

import com.artspirationbyaqsa.model.Product;
import com.artspirationbyaqsa.model.Product.ProductCategory;
import com.artspirationbyaqsa.repository.ProductRepository;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class ProductService {

    private final ProductRepository products;
    private final ProductRepository productRepository;

    public ProductService(ProductRepository products, ProductRepository productRepository) {
        this.products = products;
        this.productRepository = productRepository;
    }

    // ===== Public (site) =====

    /** Gallery (no availability filter), newest first; CUSTOM excluded. */
    public Page<Product> findPublic(Pageable pageable) {
        Pageable sorted = ensureSort(pageable, Sort.by(Sort.Direction.DESC, "createdAt"));
        return products.findByCategoryNotOrderByCreatedAtDesc(ProductCategory.CUSTOM, sorted);
    }

    /** Featured list for homepage (CUSTOM excluded). */
    public List<Product> findFeaturedPublic(int limit) {
        Page<Product> page = products.findByCategoryNotOrderByCreatedAtDesc(
                ProductCategory.CUSTOM,
                PageRequest.of(0, Math.max(1, limit), Sort.by(Sort.Direction.DESC, "createdAt"))
        );
        return page.getContent();
    }

    /** Search with optional filters; CUSTOM excluded always. */
    public Page<Product> searchProductsPublic(String q,
                                              ProductCategory category,
                                              BigDecimal minPrice,
                                              BigDecimal maxPrice,
                                              Boolean available,
                                              Pageable pageable) {
        return productRepository.searchPublic(
                q, category, minPrice, maxPrice, available,
                ProductCategory.CUSTOM, // exclude CUSTOM from public views
                pageable
        );
    }

    // ===== Admin / common =====

    public Product save(Product p) { return products.save(p); }
    public Optional<Product> findById(Long id) { return products.findById(id); }
    public void deleteById(Long id) { products.deleteById(id); }

    /** Admin: paginated listing */
    public Page<Product> findPage(Pageable pageable) {
        return productRepository.findAll(pageable);
    }

    /** Admin: total count for dashboard */
    public long count() {
        return productRepository.count();
    }

    /** Admin: simple search by query over all products (title/description) */
    public Page<Product> search(String query, Pageable pageable) {
        // Delegates to repository search across ALL categories (no exclusions).
        return productRepository.searchProducts(query, null, null, null, null, pageable);
    }

    /** Admin: search with all filters */
    public Page<Product> searchProducts(String query, ProductCategory category,
                                        BigDecimal minPrice, BigDecimal maxPrice,
                                        Boolean available, Pageable pageable) {
        return productRepository.searchProducts(query, category, minPrice, maxPrice, available, pageable);
    }

    public Page<Product> findAll(Pageable pageable) {
        return productRepository.findAll(pageable);
    }

    public long countByCategory(Product.ProductCategory category) {
        return productRepository.countByCategory(category);
    }

    // ===== Helpers =====
    private Pageable ensureSort(Pageable pageable, Sort fallback) {
        if (pageable == null) return PageRequest.of(0, 12, fallback);
        Sort s = pageable.getSort();
        if (s == null || s.isUnsorted()) {
            return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), fallback);
        }
        return pageable;
    }
}

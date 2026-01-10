package com.artspirationbyaqsa.repository;

import com.artspirationbyaqsa.model.Product;
import com.artspirationbyaqsa.model.Product.ProductCategory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    // Gallery (exclude a single category) – newest first
    Page<Product> findByCategoryNotOrderByCreatedAtDesc(ProductCategory category, Pageable pageable);

    // Public search with optional filters. The excluded category is provided as a param.
    @Query("""
           SELECT p FROM Product p
           WHERE (:excluded IS NULL OR p.category <> :excluded)
             AND (:q IS NULL OR TRIM(LOWER(:q)) = '' 
                  OR LOWER(p.title) LIKE LOWER(CONCAT('%', :q, '%')) 
                  OR LOWER(p.description) LIKE LOWER(CONCAT('%', :q, '%')))
             AND (:category IS NULL OR p.category = :category)
             AND (:minPrice IS NULL OR p.price >= :minPrice)
             AND (:maxPrice IS NULL OR p.price <= :maxPrice)
             AND (:available IS NULL OR p.isAvailable = :available)
           ORDER BY p.createdAt DESC
           """)
    Page<Product> searchPublic(@Param("q") String q,
                               @Param("category") ProductCategory category,
                               @Param("minPrice") BigDecimal minPrice,
                               @Param("maxPrice") BigDecimal maxPrice,
                               @Param("available") Boolean available,
                               @Param("excluded") ProductCategory excluded,
                               Pageable pageable);

    // Admin search (no category exclusions)
    @Query("""
           select p from Product p
           where (:q is null or lower(p.title) like lower(concat('%', :q, '%'))
                              or lower(p.description) like lower(concat('%', :q, '%')))
             and (:category is null or p.category = :category)
             and (:minPrice is null or p.price >= :minPrice)
             and (:maxPrice is null or p.price <= :maxPrice)
             and (:available is null or p.isAvailable = :available)
           """)
    Page<Product> searchProducts(@Param("q") String q,
                                 @Param("category") ProductCategory category,
                                 @Param("minPrice") BigDecimal minPrice,
                                 @Param("maxPrice") BigDecimal maxPrice,
                                 @Param("available") Boolean available,
                                 Pageable pageable);

    Optional<Product> findByTitleIgnoreCase(String title);
    long countByIsAvailableTrue();
    long countByCategory(ProductCategory category);
}

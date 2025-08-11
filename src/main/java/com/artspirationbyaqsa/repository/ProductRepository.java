package com.artspirationbyaqsa.repository;

import com.artspirationbyaqsa.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.util.List;

/**
 * Product repository extending BaseRepository (Inheritance)
 */
@Repository
public interface ProductRepository extends BaseRepository<Product> {

    // Search functionality with multiple criteria
    @Query("SELECT p FROM Product p WHERE " +
            "(:query IS NULL OR LOWER(p.title) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(p.description) LIKE LOWER(CONCAT('%', :query, '%'))) AND " +
            "(:category IS NULL OR p.category = :category) AND " +
            "(:minPrice IS NULL OR p.price >= :minPrice) AND " +
            "(:maxPrice IS NULL OR p.price <= :maxPrice) AND " +
            "(:available IS NULL OR p.isAvailable = :available)")
    Page<Product> searchProducts(@Param("query") String query,
                                 @Param("category") Product.ProductCategory category,
                                 @Param("minPrice") BigDecimal minPrice,
                                 @Param("maxPrice") BigDecimal maxPrice,
                                 @Param("available") Boolean available,
                                 Pageable pageable);

    List<Product> findByCategoryAndIsAvailableTrue(Product.ProductCategory category);

    List<Product> findByIsAvailableTrueOrderByCreatedAtDesc();

    List<Product> findTop6ByIsAvailableTrueOrderByCreatedAtDesc();

    long countByIsAvailableTrue();

    long countByCategory(Product.ProductCategory category);
}
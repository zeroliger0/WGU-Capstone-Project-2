package com.artspirationbyaqsa.repository;

import com.artspirationbyaqsa.model.CustomArtworkRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * Custom Artwork Request repository extending BaseRepository (Inheritance)
 */
@Repository
public interface CustomArtworkRequestRepository extends BaseRepository<CustomArtworkRequest> {

    @Query("SELECT c FROM CustomArtworkRequest c WHERE " +
            "(:query IS NULL OR LOWER(c.fullName) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(c.email) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(c.description) LIKE LOWER(CONCAT('%', :query, '%'))) AND " +
            "(:status IS NULL OR c.status = :status)")
    Page<CustomArtworkRequest> searchRequests(@Param("query") String query,
                                              @Param("status") CustomArtworkRequest.CustomRequestStatus status,
                                              Pageable pageable);

    List<CustomArtworkRequest> findByStatusOrderByCreatedAtDesc(CustomArtworkRequest.CustomRequestStatus status);

    long countByStatus(CustomArtworkRequest.CustomRequestStatus status);
}
package com.artspirationbyaqsa.repository;

import com.artspirationbyaqsa.model.BookingRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * BookingRequest repository extending BaseRepository (Inheritance)
 */
@Repository
public interface BookingRequestRepository extends BaseRepository<BookingRequest> {

    // Search functionality with multiple criteria
    @Query("SELECT b FROM BookingRequest b WHERE " +
            "(:query IS NULL OR LOWER(b.customerName) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(b.customerEmail) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(b.location) LIKE LOWER(CONCAT('%', :query, '%'))) AND " +
            "(:startDate IS NULL OR b.createdAt >= :startDate) AND " +
            "(:endDate IS NULL OR b.createdAt <= :endDate) AND " +
            "(:status IS NULL OR b.status = :status)")
    Page<BookingRequest> searchBookings(@Param("query") String query,
                                        @Param("startDate") LocalDateTime startDate,
                                        @Param("endDate") LocalDateTime endDate,
                                        @Param("status") BookingRequest.BookingStatus status,
                                        Pageable pageable);

    List<BookingRequest> findByStatusOrderByEventDateAsc(BookingRequest.BookingStatus status);

    List<BookingRequest> findByEventDateBetween(LocalDate startDate, LocalDate endDate);

    long countByStatus(BookingRequest.BookingStatus status);

    @Query("SELECT COUNT(b) FROM BookingRequest b WHERE b.eventDate >= CURRENT_DATE")
    long countUpcomingBookings();
}
package com.artspirationbyaqsa.service;

import com.artspirationbyaqsa.model.BookingRequest;
import com.artspirationbyaqsa.repository.BookingRequestRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;

/**
 * Booking service extending BaseService (Inheritance)
 * Demonstrates polymorphism through search method implementation
 */
@Service
public class BookingService extends BaseService<BookingRequest> {

    private final BookingRequestRepository bookingRepository;

    @Autowired
    public BookingService(BookingRequestRepository bookingRepository) {
        super(bookingRepository);
        this.bookingRepository = bookingRepository;
    }

    // Polymorphic implementation of search method
    @Override
    public Page<BookingRequest> search(String query, Pageable pageable) {
        return bookingRepository.searchBookings(query, null, null, null, pageable);
    }

    // Advanced search with multiple criteria
    public Page<BookingRequest> searchBookings(String query, LocalDate startDate, LocalDate endDate,
                                               BookingRequest.BookingStatus status, Pageable pageable) {
        return bookingRepository.searchBookings(query, startDate, endDate, status, pageable);
    }

    public List<BookingRequest> findByStatus(BookingRequest.BookingStatus status) {
        return bookingRepository.findByStatusOrderByEventDateAsc(status);
    }

    public List<BookingRequest> findByDateRange(LocalDate startDate, LocalDate endDate) {
        return bookingRepository.findByEventDateBetween(startDate, endDate);
    }

    // Override validation with booking-specific rules
    @Override
    protected void validate(BookingRequest booking) {
        super.validate(booking);

        if (booking.getCustomerName() == null || booking.getCustomerName().trim().isEmpty()) {
            throw new IllegalArgumentException("Customer name is required");
        }

        if (booking.getEventDate() == null || booking.getEventDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Event date must be in the future");
        }

        if (booking.getGuestCount() == null || booking.getGuestCount() < 1) {
            throw new IllegalArgumentException("Guest count must be at least 1");
        }

        // Calculate estimated price
        if (booking.getEstimatedPrice() == null) {
            booking.setEstimatedPrice(booking.calculateEstimatedPrice());
        }
    }

    public BookingRequest updateStatus(Long id, BookingRequest.BookingStatus status) {
        BookingRequest booking = findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found"));
        booking.setStatus(status);
        return save(booking);
    }

    public long countByStatus(BookingRequest.BookingStatus status) {
        return bookingRepository.countByStatus(status);
    }

    public long countUpcomingBookings() {
        return bookingRepository.countUpcomingBookings();
    }
}
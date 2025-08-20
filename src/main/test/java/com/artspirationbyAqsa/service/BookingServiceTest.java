package com.artspirationbyaqsa.service;

import com.artspirationbyaqsa.model.BookingRequest;
import com.artspirationbyaqsa.repository.BookingRequestRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Unit tests for BookingService
 * Tests event booking business logic
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Booking Service Tests")
class BookingServiceTest {

    @Mock
    private BookingRequestRepository bookingRepository;

    @InjectMocks
    private BookingService bookingService;

    private BookingRequest testBooking;

    @BeforeEach
    void setUp() {
        testBooking = new BookingRequest();
        testBooking.setId(1L);
        testBooking.setCustomerName("Jane Smith");
        testBooking.setCustomerEmail("jane.smith@example.com");
        testBooking.setCustomerPhone("(555) 987-6543");
        testBooking.setEventType(BookingRequest.EventType.BIRTHDAY);
        testBooking.setEventDate(LocalDate.now().plusDays(30));
        testBooking.setGuestCount(15);
        testBooking.setLocation("Community Center, Chicago");
        testBooking.setSpecialRequests("Birthday theme with balloons");
        testBooking.setStatus(BookingRequest.BookingStatus.PENDING);
        testBooking.setEstimatedPrice(new BigDecimal("425.00")); // $200 + (15 * $15)
    }

    @Test
    @DisplayName("Should save valid booking successfully")
    void testSave_ValidBooking() {
        // Arrange
        when(bookingRepository.save(any(BookingRequest.class))).thenReturn(testBooking);

        // Act
        BookingRequest result = bookingService.save(testBooking);

        // Assert
        assertNotNull(result, "Saved booking should not be null");
        assertEquals("Jane Smith", result.getCustomerName());
        assertEquals(BookingRequest.EventType.BIRTHDAY, result.getEventType());
        assertEquals(15, result.getGuestCount());
        assertEquals(BookingRequest.BookingStatus.PENDING, result.getStatus());
        assertNotNull(result.getEstimatedPrice(), "Estimated price should be calculated");
        verify(bookingRepository, times(1)).save(testBooking);
    }

    @Test
    @DisplayName("Should reject booking with null customer name")
    void testSave_InvalidBooking_NullCustomerName() {
        // Arrange
        BookingRequest invalidBooking = new BookingRequest();
        invalidBooking.setCustomerEmail("test@example.com");
        invalidBooking.setEventType(BookingRequest.EventType.PRIVATE);
        invalidBooking.setEventDate(LocalDate.now().plusDays(30));
        invalidBooking.setGuestCount(10);
        invalidBooking.setLocation("Test Location");

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> bookingService.save(invalidBooking),
                "Should throw exception for null customer name"
        );

        assertEquals("Customer name is required", exception.getMessage());
        verify(bookingRepository, never()).save(any(BookingRequest.class));
    }

    @Test
    @DisplayName("Should reject booking with past event date")
    void testSave_InvalidBooking_PastEventDate() {
        // Arrange
        BookingRequest invalidBooking = new BookingRequest();
        invalidBooking.setCustomerName("Test Customer");
        invalidBooking.setCustomerEmail("test@example.com");
        invalidBooking.setEventType(BookingRequest.EventType.WEDDING);
        invalidBooking.setEventDate(LocalDate.now().minusDays(1)); // Past date
        invalidBooking.setGuestCount(25);
        invalidBooking.setLocation("Wedding Venue");

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> bookingService.save(invalidBooking),
                "Should throw exception for past event date"
        );

        assertEquals("Event date must be in the future", exception.getMessage());
        verify(bookingRepository, never()).save(any(BookingRequest.class));
    }

    @Test
    @DisplayName("Should reject booking with invalid guest count")
    void testSave_InvalidBooking_InvalidGuestCount() {
        // Arrange
        BookingRequest invalidBooking = new BookingRequest();
        invalidBooking.setCustomerName("Test Customer");
        invalidBooking.setCustomerEmail("test@example.com");
        invalidBooking.setEventType(BookingRequest.EventType.CORPORATE);
        invalidBooking.setEventDate(LocalDate.now().plusDays(30));
        invalidBooking.setGuestCount(0); // Invalid guest count
        invalidBooking.setLocation("Office Building");

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> bookingService.save(invalidBooking),
                "Should throw exception for invalid guest count"
        );

        assertEquals("Guest count must be at least 1", exception.getMessage());
        verify(bookingRepository, never()).save(any(BookingRequest.class));
    }

    @Test
    @DisplayName("Should find booking by ID successfully")
    void testFindById_Success() {
        // Arrange
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(testBooking));

        // Act
        Optional<BookingRequest> result = bookingService.findById(1L);

        // Assert
        assertTrue(result.isPresent(), "Booking should be found");
        assertEquals("Jane Smith", result.get().getCustomerName());
        assertEquals(BookingRequest.EventType.BIRTHDAY, result.get().getEventType());
        verify(bookingRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Should update booking status successfully")
    void testUpdateStatus() {
        // Arrange
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(testBooking));
        when(bookingRepository.save(any(BookingRequest.class))).thenReturn(testBooking);

        // Act
        BookingRequest result = bookingService.updateStatus(1L, BookingRequest.BookingStatus.CONFIRMED);

        // Assert
        assertNotNull(result, "Updated booking should not be null");
        assertEquals(BookingRequest.BookingStatus.CONFIRMED, testBooking.getStatus());
        verify(bookingRepository, times(1)).findById(1L);
        verify(bookingRepository, times(1)).save(testBooking);
    }

    @Test
    @DisplayName("Should search bookings with filters")
    void testSearchBookings() {
        // Arrange
        String query = "jane";
        LocalDateTime startDate = LocalDateTime.now().minusDays(30);
        LocalDateTime endDate = LocalDateTime.now().plusDays(30);
        BookingRequest.BookingStatus status = BookingRequest.BookingStatus.PENDING;
        Pageable pageable = PageRequest.of(0, 10);

        Page<BookingRequest> expectedPage = new PageImpl<>(Arrays.asList(testBooking));

        when(bookingRepository.searchBookings(query, startDate, endDate, status, pageable))
                .thenReturn(expectedPage);

        // Act
        Page<BookingRequest> result = bookingService.searchBookings(query, startDate, endDate, status, pageable);

        // Assert
        assertNotNull(result, "Search results should not be null");
        assertEquals(1, result.getContent().size(), "Should return 1 matching booking");
        assertEquals("Jane Smith", result.getContent().get(0).getCustomerName());
        verify(bookingRepository, times(1)).searchBookings(query, startDate, endDate, status, pageable);
    }

    @Test
    @DisplayName("Should find bookings by status")
    void testFindByStatus() {
        // Arrange
        BookingRequest.BookingStatus status = BookingRequest.BookingStatus.PENDING;
        when(bookingRepository.findByStatusOrderByEventDateAsc(status))
                .thenReturn(Arrays.asList(testBooking));

        // Act
        List<BookingRequest> result = bookingService.findByStatus(status);

        // Assert
        assertNotNull(result, "Result should not be null");
        assertEquals(1, result.size(), "Should return 1 pending booking");
        assertEquals(status, result.get(0).getStatus());
        verify(bookingRepository, times(1)).findByStatusOrderByEventDateAsc(status);
    }

    @Test
    @DisplayName("Should count bookings by status")
    void testCountByStatus() {
        // Arrange
        BookingRequest.BookingStatus status = BookingRequest.BookingStatus.CONFIRMED;
        when(bookingRepository.countByStatus(status)).thenReturn(3L);

        // Act
        long result = bookingService.countByStatus(status);

        // Assert
        assertEquals(3L, result, "Should return correct count for status");
        verify(bookingRepository, times(1)).countByStatus(status);
    }

    @Test
    @DisplayName("Should calculate estimated price correctly")
    void testCalculateEstimatedPrice() {
        // Arrange
        BookingRequest booking = new BookingRequest();
        booking.setGuestCount(20);

        // Act
        BigDecimal result = booking.calculateEstimatedPrice();

        // Assert
        assertEquals(new BigDecimal("500.00"), result, "Should calculate $200 base + (20 * $15)");
    }

    @Test
    @DisplayName("Should find bookings by date range")
    void testFindByDateRange() {
        // Arrange
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = LocalDate.now().plusDays(90);

        when(bookingRepository.findByEventDateBetween(startDate, endDate))
                .thenReturn(Arrays.asList(testBooking));

        // Act
        List<BookingRequest> result = bookingService.findByDateRange(startDate, endDate);

        // Assert
        assertNotNull(result, "Result should not be null");
        assertEquals(1, result.size(), "Should return 1 booking in date range");
        verify(bookingRepository, times(1)).findByEventDateBetween(startDate, endDate);
    }
}
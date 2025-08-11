package com.artspirationbyaqsa.service;

import com.artspirationbyaqsa.model.BookingRequest;
import com.artspirationbyaqsa.repository.BookingRequestRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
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
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Unit tests for BookingService demonstrating testing methodology
 */
@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private BookingRequestRepository bookingRepository;

    @InjectMocks
    private BookingService bookingService;

    private BookingRequest testBooking;
    private List<BookingRequest> testBookings;

    @BeforeEach
    void setUp() {
        // Test data setup
        testBooking = new BookingRequest();
        testBooking.setId(1L);
        testBooking.setCustomerName("John Doe");
        testBooking.setCustomerEmail("john@example.com");
        testBooking.setCustomerPhone("555-1234");
        testBooking.setEventType(BookingRequest.EventType.BIRTHDAY);
        testBooking.setEventDate(LocalDate.now().plusDays(30));
        testBooking.setGuestCount(15);
        testBooking.setLocation("Community Center");
        testBooking.setStatus(BookingRequest.BookingStatus.PENDING);

        BookingRequest booking2 = new BookingRequest();
        booking2.setId(2L);
        booking2.setCustomerName("Jane Smith");
        booking2.setCustomerEmail("jane@example.com");
        booking2.setCustomerPhone("555-5678");
        booking2.setEventType(BookingRequest.EventType.WEDDING);
        booking2.setEventDate(LocalDate.now().plusDays(60));
        booking2.setGuestCount(25);
        booking2.setLocation("Garden Venue");
        booking2.setStatus(BookingRequest.BookingStatus.CONFIRMED);

        testBookings = Arrays.asList(testBooking, booking2);
    }

    @Test
    void testFindById_Success() {
        // Arrange
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(testBooking));

        // Act
        Optional<BookingRequest> result = bookingService.findById(1L);

        // Assert
        assertTrue(result.isPresent());
        assertEquals("John Doe", result.get().getCustomerName());
        assertEquals(BookingRequest.EventType.BIRTHDAY, result.get().getEventType());
        verify(bookingRepository, times(1)).findById(1L);
    }

    @Test
    void testSave_ValidBooking() {
        // Arrange
        BookingRequest newBooking = new BookingRequest();
        newBooking.setCustomerName("Test Customer");
        newBooking.setCustomerEmail("test@example.com");
        newBooking.setCustomerPhone("555-0000");
        newBooking.setEventType(BookingRequest.EventType.CORPORATE);
        newBooking.setEventDate(LocalDate.now().plusDays(45));
        newBooking.setGuestCount(20);
        newBooking.setLocation("Office Building");

        when(bookingRepository.save(any(BookingRequest.class))).thenReturn(newBooking);

        // Act
        BookingRequest result = bookingService.save(newBooking);

        // Assert
        assertNotNull(result);
        assertEquals("Test Customer", result.getCustomerName());
        assertNotNull(result.getEstimatedPrice());
        verify(bookingRepository, times(1)).save(newBooking);
    }

    @Test
    void testSave_InvalidBooking_NullCustomerName() {
        // Arrange
        BookingRequest invalidBooking = new BookingRequest();
        invalidBooking.setCustomerEmail("test@example.com");
        invalidBooking.setEventDate(LocalDate.now().plusDays(30));
        invalidBooking.setGuestCount(10);

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> bookingService.save(invalidBooking)
        );

        assertEquals("Customer name is required", exception.getMessage());
        verify(bookingRepository, never()).save(any(BookingRequest.class));
    }

    @Test
    void testSave_InvalidBooking_PastEventDate() {
        // Arrange
        BookingRequest invalidBooking = new BookingRequest();
        invalidBooking.setCustomerName("Test Customer");
        invalidBooking.setCustomerEmail("test@example.com");
        invalidBooking.setEventDate(LocalDate.now().minusDays(1)); // Past date
        invalidBooking.setGuestCount(10);

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> bookingService.save(invalidBooking)
        );

        assertEquals("Event date must be in the future", exception.getMessage());
        verify(bookingRepository, never()).save(any(BookingRequest.class));
    }

    @Test
    void testSave_InvalidBooking_InvalidGuestCount() {
        // Arrange
        BookingRequest invalidBooking = new BookingRequest();
        invalidBooking.setCustomerName("Test Customer");
        invalidBooking.setCustomerEmail("test@example.com");
        invalidBooking.setEventDate(LocalDate.now().plusDays(30));
        invalidBooking.setGuestCount(0); // Invalid guest count

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> bookingService.save(invalidBooking)
        );

        assertEquals("Guest count must be at least 1", exception.getMessage());
        verify(bookingRepository, never()).save(any(BookingRequest.class));
    }

    @Test
    void testSearch_WithQuery() {
        // Arrange
        String searchQuery = "john";
        Pageable pageable = PageRequest.of(0, 10);
        Page<BookingRequest> expectedPage = new PageImpl<>(Arrays.asList(testBooking));

        when(bookingRepository.searchBookings(eq(searchQuery), eq(null), eq(null), eq(null), eq(pageable)))
                .thenReturn(expectedPage);

        // Act
        Page<BookingRequest> result = bookingService.search(searchQuery, pageable);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals("John Doe", result.getContent().get(0).getCustomerName());
        verify(bookingRepository, times(1)).searchBookings(searchQuery, null, null, null, pageable);
    }

    @Test
    void testSearchBookings_WithFilters() {
        // Arrange
        String query = "event";
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = LocalDate.now().plusDays(90);
        BookingRequest.BookingStatus status = BookingRequest.BookingStatus.PENDING;
        Pageable pageable = PageRequest.of(0, 10);

        Page<BookingRequest> expectedPage = new PageImpl<>(Arrays.asList(testBooking));

        when(bookingRepository.searchBookings(query, startDate, endDate, status, pageable))
                .thenReturn(expectedPage);

        // Act
        Page<BookingRequest> result = bookingService.searchBookings(query, startDate, endDate, status, pageable);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        verify(bookingRepository, times(1)).searchBookings(query, startDate, endDate, status, pageable);
    }

    @Test
    void testFindByStatus() {
        // Arrange
        BookingRequest.BookingStatus status = BookingRequest.BookingStatus.PENDING;
        when(bookingRepository.findByStatusOrderByEventDateAsc(status))
                .thenReturn(Arrays.asList(testBooking));

        // Act
        List<BookingRequest> result = bookingService.findByStatus(status);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(status, result.get(0).getStatus());
        verify(bookingRepository, times(1)).findByStatusOrderByEventDateAsc(status);
    }

    @Test
    void testUpdateStatus() {
        // Arrange
        Long bookingId = 1L;
        BookingRequest.BookingStatus newStatus = BookingRequest.BookingStatus.CONFIRMED;

        when(bookingRepository.findById(bookingId)).thenReturn(Optional.of(testBooking));
        when(bookingRepository.save(any(BookingRequest.class))).thenReturn(testBooking);

        // Act
        BookingRequest result = bookingService.updateStatus(bookingId, newStatus);

        // Assert
        assertNotNull(result);
        assertEquals(newStatus, testBooking.getStatus());
        verify(bookingRepository, times(1)).findById(bookingId);
        verify(bookingRepository, times(1)).save(testBooking);
    }

    @Test
    void testUpdateStatus_BookingNotFound() {
        // Arrange
        Long bookingId = 999L;
        BookingRequest.BookingStatus newStatus = BookingRequest.BookingStatus.CONFIRMED;

        when(bookingRepository.findById(bookingId)).thenReturn(Optional.empty());

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> bookingService.updateStatus(bookingId, newStatus)
        );

        assertEquals("Booking not found", exception.getMessage());
        verify(bookingRepository, times(1)).findById(bookingId);
        verify(bookingRepository, never()).save(any(BookingRequest.class));
    }

    @Test
    void testFindByDateRange() {
        // Arrange
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = LocalDate.now().plusDays(90);

        when(bookingRepository.findByEventDateBetween(startDate, endDate))
                .thenReturn(testBookings);

        // Act
        List<BookingRequest> result = bookingService.findByDateRange(startDate, endDate);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(bookingRepository, times(1)).findByEventDateBetween(startDate, endDate);
    }

    @Test
    void testCountByStatus() {
        // Arrange
        BookingRequest.BookingStatus status = BookingRequest.BookingStatus.PENDING;
        when(bookingRepository.countByStatus(status)).thenReturn(3L);

        // Act
        long result = bookingService.countByStatus(status);

        // Assert
        assertEquals(3L, result);
        verify(bookingRepository, times(1)).countByStatus(status);
    }

    @Test
    void testCountUpcomingBookings() {
        // Arrange
        when(bookingRepository.countUpcomingBookings()).thenReturn(5L);

        // Act
        long result = bookingService.countUpcomingBookings();

        // Assert
        assertEquals(5L, result);
        verify(bookingRepository, times(1)).countUpcomingBookings();
    }

    @Test
    void testCalculateEstimatedPrice() {
        // Arrange
        BookingRequest booking = new BookingRequest();
        booking.setGuestCount(20);

        // Act
        BigDecimal result = booking.calculateEstimatedPrice();

        // Assert
        assertEquals(new BigDecimal("500.00"), result); // 200 base + (20 * 15)
    }
}
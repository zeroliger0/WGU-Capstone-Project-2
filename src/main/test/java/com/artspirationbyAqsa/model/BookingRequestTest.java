package com.artspirationbyaqsa.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for BookingRequest model
 * Tests pricing calculations and business logic
 */
@DisplayName("Booking Request Model Tests")
class BookingRequestTest {

    private BookingRequest booking;

    @BeforeEach
    void setUp() {
        booking = new BookingRequest();
        booking.setCustomerName("Jane Smith");
        booking.setCustomerEmail("jane@example.com");
        booking.setCustomerPhone("555-9876");
        booking.setEventType(BookingRequest.EventType.BIRTHDAY);
        booking.setEventDate(LocalDate.now().plusDays(30));
        booking.setLocation("Community Center");
    }

    @Test
    @DisplayName("Should calculate estimated price correctly for small group")
    void testCalculateEstimatedPrice_SmallGroup() {
        // Arrange
        booking.setGuestCount(5);

        // Act
        BigDecimal result = booking.calculateEstimatedPrice();

        // Assert
        assertEquals(new BigDecimal("275.00"), result,
                "Price should be $200 base + (5 guests × $15) = $275");
    }

    @Test
    @DisplayName("Should calculate estimated price correctly for medium group")
    void testCalculateEstimatedPrice_MediumGroup() {
        // Arrange
        booking.setGuestCount(15);

        // Act
        BigDecimal result = booking.calculateEstimatedPrice();

        // Assert
        assertEquals(new BigDecimal("425.00"), result,
                "Price should be $200 base + (15 guests × $15) = $425");
    }

    @Test
    @DisplayName("Should calculate estimated price correctly for large group")
    void testCalculateEstimatedPrice_LargeGroup() {
        // Arrange
        booking.setGuestCount(30);

        // Act
        BigDecimal result = booking.calculateEstimatedPrice();

        // Assert
        assertEquals(new BigDecimal("650.00"), result,
                "Price should be $200 base + (30 guests × $15) = $650");
    }

    @Test
    @DisplayName("Should calculate minimum price for 1 guest")
    void testCalculateEstimatedPrice_MinimumGuests() {
        // Arrange
        booking.setGuestCount(1);

        // Act
        BigDecimal result = booking.calculateEstimatedPrice();

        // Assert
        assertEquals(new BigDecimal("215.00"), result,
                "Price should be $200 base + (1 guest × $15) = $215");
    }

    @Test
    @DisplayName("Should create booking with constructor")
    void testBookingConstructor() {
        // Act
        BookingRequest newBooking = new BookingRequest(
                "Test Customer",
                "test@example.com",
                "555-0000",
                BookingRequest.EventType.WEDDING,
                LocalDate.now().plusDays(60),
                25,
                "Wedding Venue"
        );

        // Assert
        assertEquals("Test Customer", newBooking.getCustomerName());
        assertEquals("test@example.com", newBooking.getCustomerEmail());
        assertEquals("555-0000", newBooking.getCustomerPhone());
        assertEquals(BookingRequest.EventType.WEDDING, newBooking.getEventType());
        assertEquals(25, newBooking.getGuestCount());
        assertEquals("Wedding Venue", newBooking.getLocation());
        assertEquals(BookingRequest.BookingStatus.PENDING, newBooking.getStatus());
    }

    @Test
    @DisplayName("Should have correct default status")
    void testDefaultStatus() {
        // Arrange
        BookingRequest newBooking = new BookingRequest();

        // Assert
        assertEquals(BookingRequest.BookingStatus.PENDING, newBooking.getStatus(),
                "Default status should be PENDING");
    }

    @Test
    @DisplayName("Should handle different event types")
    void testEventTypes() {
        // Test Birthday
        booking.setEventType(BookingRequest.EventType.BIRTHDAY);
        assertEquals(BookingRequest.EventType.BIRTHDAY, booking.getEventType());

        // Test Wedding
        booking.setEventType(BookingRequest.EventType.WEDDING);
        assertEquals(BookingRequest.EventType.WEDDING, booking.getEventType());

        // Test Corporate
        booking.setEventType(BookingRequest.EventType.CORPORATE);
        assertEquals(BookingRequest.EventType.CORPORATE, booking.getEventType());

        // Test Private
        booking.setEventType(BookingRequest.EventType.PRIVATE);
        assertEquals(BookingRequest.EventType.PRIVATE, booking.getEventType());
    }

    @Test
    @DisplayName("Should validate pricing formula consistency")
    void testPricingFormulaConsistency() {
        // Test multiple guest counts to ensure formula is consistent
        int[] guestCounts = {1, 5, 10, 15, 20, 25, 30, 50};

        for (int guests : guestCounts) {
            booking.setGuestCount(guests);
            BigDecimal calculated = booking.calculateEstimatedPrice();
            BigDecimal expected = new BigDecimal("200.00").add(
                    new BigDecimal("15.00").multiply(new BigDecimal(guests))
            );

            assertEquals(expected, calculated,
                    String.format("Price calculation should be consistent for %d guests", guests));
        }
    }
}
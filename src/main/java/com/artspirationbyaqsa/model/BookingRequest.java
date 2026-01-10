package com.artspirationbyaqsa.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * BookingRequest entity extending BaseEntity (Inheritance)
 */
@Entity
@Table(name = "booking_requests")
public class BookingRequest extends BaseEntity {

    @NotBlank(message = "Customer name is required")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    @Column(name = "customer_name", nullable = false)
    private String customerName;

    @NotBlank(message = "Email is required")
    @Email(message = "Please provide a valid email address")
    @Column(name = "customer_email", nullable = false)
    private String customerEmail;

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^[\\d\\s\\-\\+\\(\\)]+$", message = "Please provide a valid phone number")
    @Column(name = "customer_phone", nullable = false)
    private String customerPhone;

    @NotNull(message = "Service type is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "service_type", nullable = false)
    private ServiceType serviceType;

    @NotNull(message = "Occasion is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "occasion", nullable = false)
    private Occasion occasion;

    @NotNull(message = "Event date is required")
    @Future(message = "Event date must be in the future")
    @Column(name = "event_date", nullable = false)
    private LocalDate eventDate;

    @NotNull(message = "Guest count is required")
    @Min(value = 1, message = "Must have at least 1 guest")
    @Column(name = "guest_count", nullable = false)
    private Integer guestCount;

    @NotBlank(message = "Location is required")
    @Size(min = 5, max = 500, message = "Location must be between 5 and 500 characters")
    @Column(nullable = false)
    private String location;

    @Size(max = 1000, message = "Special requests cannot exceed 1000 characters")
    @Column(name = "special_requests", columnDefinition = "TEXT")
    private String specialRequests;

    @NotNull(message = "Status is required")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BookingStatus status = BookingStatus.PENDING;

    @Column(name = "estimated_price", precision = 10, scale = 2)
    private BigDecimal estimatedPrice;

    // Constructors
    public BookingRequest() {}

    public BookingRequest(String customerName, String customerEmail, String customerPhone,
                          ServiceType serviceType, Occasion occasion, LocalDate eventDate, Integer guestCount, String location) {
        this.customerName = customerName;
        this.customerEmail = customerEmail;
        this.customerPhone = customerPhone;
        this.serviceType = serviceType;
        this.occasion = occasion;
        this.eventDate = eventDate;
        this.guestCount = guestCount;
        this.location = location;
        this.status = BookingStatus.PENDING;
    }

    // Business logic method
    public BigDecimal calculateEstimatedPrice() {
        if (serviceType == ServiceType.PAINTING) {
            BigDecimal basePrice = new BigDecimal("200.00");
            BigDecimal pricePerGuest = new BigDecimal("15.00");
            return basePrice.add(pricePerGuest.multiply(new BigDecimal(guestCount)));
        } else if (serviceType == ServiceType.CALLIGRAPHY) {
            return new BigDecimal("500.00");
        }
        return BigDecimal.ZERO;
    }

    // Getters and Setters (Encapsulation)
    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public void setCustomerEmail(String customerEmail) {
        this.customerEmail = customerEmail;
    }

    public String getCustomerPhone() {
        return customerPhone;
    }

    public void setCustomerPhone(String customerPhone) {
        this.customerPhone = customerPhone;
    }

    public ServiceType getServiceType() {
        return serviceType;
    }

    public void setServiceType(ServiceType serviceType) {
        this.serviceType = serviceType;
    }

    public Occasion getOccasion() {
        return occasion;
    }

    public void setOccasion(Occasion occasion) {
        this.occasion = occasion;
    }

    public LocalDate getEventDate() {
        return eventDate;
    }

    public void setEventDate(LocalDate eventDate) {
        this.eventDate = eventDate;
    }

    public Integer getGuestCount() {
        return guestCount;
    }

    public void setGuestCount(Integer guestCount) {
        this.guestCount = guestCount;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getSpecialRequests() {
        return specialRequests;
    }

    public void setSpecialRequests(String specialRequests) {
        this.specialRequests = specialRequests;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public void setStatus(BookingStatus status) {
        this.status = status;
    }

    public BigDecimal getEstimatedPrice() {
        return estimatedPrice;
    }

    public void setEstimatedPrice(BigDecimal estimatedPrice) {
        this.estimatedPrice = estimatedPrice;
    }

    public enum ServiceType {
        PAINTING, CALLIGRAPHY
    }

    public enum Occasion {
        BIRTHDAY, WEDDING, CORPORATE, PRIVATE, OTHER
    }

    public enum BookingStatus {
        PENDING, CONFIRMED, COMPLETED, CANCELLED
    }
}
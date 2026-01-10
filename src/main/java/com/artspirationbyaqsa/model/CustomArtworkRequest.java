package com.artspirationbyaqsa.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.List;

/**
 * Custom Artwork Request entity extending BaseEntity (Inheritance)
 */
@Entity
@Table(name = "custom_artwork_requests")
public class CustomArtworkRequest extends BaseEntity {

    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    @Column(name = "full_name", nullable = false)
    private String fullName;

    @NotBlank(message = "Email is required")
    @Email(message = "Please provide a valid email address")
    @Column(nullable = false)
    private String email;

    @Pattern(regexp = "^[\\d\\s\\-\\+\\(\\)]*$", message = "Please provide a valid phone number")
    private String phone;

    @Column(name = "reference_url")
    private String referenceUrl;

    @NotBlank(message = "Description is required")
    @Size(min = 10, max = 5000, message = "Description must be between 10 and 5000 characters")
    @Column(columnDefinition = "TEXT", nullable = false)
    private String description;

    @NotBlank(message = "Size is required")
    @Column(nullable = false)
    private String size;

    @ElementCollection
    @CollectionTable(name = "custom_request_materials", joinColumns = @JoinColumn(name = "request_id"))
    @Column(name = "material")
    private List<String> materials;

    @Column(name = "needed_by")
    private LocalDate neededBy;

    @NotNull(message = "Status is required")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CustomRequestStatus status = CustomRequestStatus.PENDING;

    // Constructors
    public CustomArtworkRequest() {}

    public CustomArtworkRequest(String fullName, String email, String description, String size) {
        this.fullName = fullName;
        this.email = email;
        this.description = description;
        this.size = size;
        this.status = CustomRequestStatus.PENDING;
    }

    // Getters and Setters
    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getReferenceUrl() {
        return referenceUrl;
    }

    public void setReferenceUrl(String referenceUrl) {
        this.referenceUrl = referenceUrl;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getSize() {
        return size;
    }

    public void setSize(String size) {
        this.size = size;
    }

    public List<String> getMaterials() {
        return materials;
    }

    public void setMaterials(List<String> materials) {
        this.materials = materials;
    }

    public LocalDate getNeededBy() {
        return neededBy;
    }

    public void setNeededBy(LocalDate neededBy) {
        this.neededBy = neededBy;
    }

    public CustomRequestStatus getStatus() {
        return status;
    }

    public void setStatus(CustomRequestStatus status) {
        this.status = status;
    }

    public enum CustomRequestStatus {
        PENDING, REVIEWING, QUOTED, ACCEPTED, IN_PROGRESS, COMPLETED, CANCELLED
    }
}
package com.artspirationbyaqsa.model;

import com.artspirationbyaqsa.util.GoogleDriveImageUtil;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

/**
 * Product entity extending BaseEntity (Inheritance)
 */
@Entity
@Table(name = "products")
public class Product extends BaseEntity {

    @NotBlank(message = "Title is required")
    @Size(min = 2, max = 200, message = "Title must be between 2 and 200 characters")
    @Column(nullable = false)
    private String title;

    @NotBlank(message = "Description is required")
    @Size(min = 10, max = 1000, message = "Description must be between 10 and 1000 characters")
    @Column(columnDefinition = "TEXT")
    private String description;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.01", message = "Price must be greater than 0")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @NotBlank(message = "Image URL is required")
    @Column(name = "image_url", nullable = false)
    private String imageUrl;

    @NotNull(message = "Category is required")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProductCategory category;

    @Column(name = "is_available", nullable = false)
    private Boolean isAvailable = true;

    private String dimensions;
    private String materials;

    // Constructors
    public Product() {}

    public Product(String title, String description, BigDecimal price, String imageUrl, ProductCategory category) {
        this.title = title;
        this.description = description;
        this.price = price;
        this.setImageUrl(imageUrl); // Use setter to trigger URL conversion
        this.category = category;
        this.isAvailable = true;
    }

    // Getters and Setters (Encapsulation)
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    /**
     * Sets the image URL and automatically converts Google Drive URLs to direct image URLs
     */
    public void setImageUrl(String imageUrl) {
        this.imageUrl = GoogleDriveImageUtil.convertToDirectImageUrl(imageUrl);
    }

    /**
     * Gets the original image URL before any conversion (for editing purposes)
     */
    public String getOriginalImageUrl() {
        return imageUrl;
    }

    /**
     * Gets a display-ready image URL with fallback
     */
    public String getDisplayImageUrl() {
        if (imageUrl == null || imageUrl.trim().isEmpty()) {
            return "/images/no-image.png";
        }
        return imageUrl;
    }

    public ProductCategory getCategory() {
        return category;
    }

    public void setCategory(ProductCategory category) {
        this.category = category;
    }

    public Boolean getIsAvailable() {
        return isAvailable;
    }

    public void setIsAvailable(Boolean isAvailable) {
        this.isAvailable = isAvailable;
    }

    public String getDimensions() {
        return dimensions;
    }

    public void setDimensions(String dimensions) {
        this.dimensions = dimensions;
    }

    public String getMaterials() {
        return materials;
    }

    public void setMaterials(String materials) {
        this.materials = materials;
    }

    public enum ProductCategory {
        CALLIGRAPHY, PAINTING, CUSTOM
    }
}
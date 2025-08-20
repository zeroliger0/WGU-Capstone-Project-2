package com.artspirationbyaqsa.util;

import com.artspirationbyaqsa.util.GoogleDriveImageUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for GoogleDriveImageUtil
 * Tests URL conversion functionality
 */
@DisplayName("Google Drive Image Util Tests")
class GoogleDriveImageUtilTest {

    @Test
    @DisplayName("Should convert Google Drive sharing URL to direct image URL")
    void testConvertToDirectImageUrl_ValidGoogleDriveUrl() {
        // Arrange
        String googleDriveUrl = "https://drive.google.com/file/d/1BxiMVs0XRA5nFMdKvBdBZjgmUUqptlbs74OgvE2upms/view?usp=sharing";

        // Act
        String result = GoogleDriveImageUtil.convertToDirectImageUrl(googleDriveUrl);

        // Assert
        assertTrue(result.startsWith("https://drive.google.com/thumbnail?id="),
                "Should convert to thumbnail URL");
        assertTrue(result.contains("1BxiMVs0XRA5nFMdKvBdBZjgmUUqptlbs74OgvE2upms"),
                "Should contain the correct file ID");
        assertTrue(result.contains("&sz=w800"), "Should include size parameter");
    }

    @Test
    @DisplayName("Should convert Google Drive open URL to direct image URL")
    void testConvertToDirectImageUrl_GoogleDriveOpenUrl() {
        // Arrange
        String googleDriveOpenUrl = "https://drive.google.com/open?id=1BxiMVs0XRA5nFMdKvBdBZjgmUUqptlbs74OgvE2upms";

        // Act
        String result = GoogleDriveImageUtil.convertToDirectImageUrl(googleDriveOpenUrl);

        // Assert
        assertTrue(result.startsWith("https://drive.google.com/thumbnail?id="),
                "Should convert open URL to thumbnail URL");
        assertTrue(result.contains("1BxiMVs0XRA5nFMdKvBdBZjgmUUqptlbs74OgvE2upms"),
                "Should contain the correct file ID");
    }

    @Test
    @DisplayName("Should leave regular URLs unchanged")
    void testConvertToDirectImageUrl_RegularUrl() {
        // Arrange
        String regularUrl = "https://example.com/image.jpg";

        // Act
        String result = GoogleDriveImageUtil.convertToDirectImageUrl(regularUrl);

        // Assert
        assertEquals(regularUrl, result, "Regular URLs should remain unchanged");
    }

    @Test
    @DisplayName("Should handle null URL gracefully")
    void testConvertToDirectImageUrl_NullUrl() {
        // Act
        String result = GoogleDriveImageUtil.convertToDirectImageUrl(null);

        // Assert
        assertNull(result, "Null URL should remain null");
    }

    @Test
    @DisplayName("Should handle empty URL gracefully")
    void testConvertToDirectImageUrl_EmptyUrl() {
        // Act
        String result = GoogleDriveImageUtil.convertToDirectImageUrl("");

        // Assert
        assertEquals("", result, "Empty URL should remain empty");
    }

    @Test
    @DisplayName("Should detect Google Drive URLs correctly")
    void testIsGoogleDriveUrl() {
        // Test Google Drive URLs
        assertTrue(GoogleDriveImageUtil.isGoogleDriveUrl(
                        "https://drive.google.com/file/d/123/view"),
                "Should detect Google Drive file URL");
        assertTrue(GoogleDriveImageUtil.isGoogleDriveUrl(
                        "https://drive.google.com/open?id=123"),
                "Should detect Google Drive open URL");

        // Test non-Google Drive URLs
        assertFalse(GoogleDriveImageUtil.isGoogleDriveUrl("https://example.com/image.jpg"),
                "Should not detect regular URL as Google Drive");
        assertFalse(GoogleDriveImageUtil.isGoogleDriveUrl(null),
                "Should handle null URL");
        assertFalse(GoogleDriveImageUtil.isGoogleDriveUrl(""),
                "Should handle empty URL");
    }

    @Test
    @DisplayName("Should handle malformed Google Drive URLs")
    void testConvertToDirectImageUrl_MalformedGoogleDriveUrl() {
        // Arrange
        String malformedUrl = "https://drive.google.com/file/invalid-format";

        // Act
        String result = GoogleDriveImageUtil.convertToDirectImageUrl(malformedUrl);

        // Assert
        assertEquals(malformedUrl, result, "Malformed Google Drive URLs should remain unchanged");
    }

    @Test
    @DisplayName("Should extract file ID correctly from various formats")
    void testFileIdExtraction() {
        // Test different Google Drive URL formats
        String[] testUrls = {
                "https://drive.google.com/file/d/1BxiMVs0XRA5nFMdKvBdBZjgmUUqptlbs74OgvE2upms/view?usp=sharing",
                "https://drive.google.com/file/d/1BxiMVs0XRA5nFMdKvBdBZjgmUUqptlbs74OgvE2upms/view",
                "https://drive.google.com/open?id=1BxiMVs0XRA5nFMdKvBdBZjgmUUqptlbs74OgvE2upms"
        };

        for (String url : testUrls) {
            String result = GoogleDriveImageUtil.convertToDirectImageUrl(url);
            assertTrue(result.contains("1BxiMVs0XRA5nFMdKvBdBZjgmUUqptlbs74OgvE2upms"),
                    "Should extract file ID from: " + url);
        }
    }
}
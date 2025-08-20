package com.artspirationbyaqsa.util;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Utility class for handling Google Drive image URLs
 */
public class GoogleDriveImageUtil {

    private static final Pattern GOOGLE_DRIVE_PATTERN =
            Pattern.compile("https://drive\\.google\\.com/file/d/([a-zA-Z0-9_-]+)");

    private static final Pattern GOOGLE_DRIVE_OPEN_PATTERN =
            Pattern.compile("https://drive\\.google\\.com/open\\?id=([a-zA-Z0-9_-]+)");

    /**
     * Converts a Google Drive sharing URL to a direct image URL
     *
     * @param url The Google Drive sharing URL
     * @return Direct image URL or original URL if not a Google Drive link
     */
    public static String convertToDirectImageUrl(String url) {
        if (url == null || url.trim().isEmpty()) {
            return url;
        }

        String fileId = extractFileId(url);
        if (fileId != null) {
            return "https://drive.google.com/thumbnail?id=" + fileId + "&sz=w800";
        }

        // Return original URL if it's not a Google Drive link
        return url;
    }

    /**
     * Extracts the file ID from various Google Drive URL formats
     *
     * @param url The Google Drive URL
     * @return File ID or null if not found
     */
    private static String extractFileId(String url) {
        // Try pattern: https://drive.google.com/file/d/FILE_ID/view?usp=sharing
        Matcher matcher = GOOGLE_DRIVE_PATTERN.matcher(url);
        if (matcher.find()) {
            return matcher.group(1);
        }

        // Try pattern: https://drive.google.com/open?id=FILE_ID
        matcher = GOOGLE_DRIVE_OPEN_PATTERN.matcher(url);
        if (matcher.find()) {
            return matcher.group(1);
        }

        return null;
    }

    /**
     * Checks if a URL is a Google Drive link
     *
     * @param url The URL to check
     * @return true if it's a Google Drive link
     */
    public static boolean isGoogleDriveUrl(String url) {
        return url != null && url.contains("drive.google.com");
    }
}
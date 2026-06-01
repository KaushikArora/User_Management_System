package com.xebia.ums.service;

import org.springframework.web.multipart.MultipartFile;

/**
 * Service interface for file storage operations.
 * Supports Cloudinary cloud storage with CDN delivery.
 *
 * @author Gs Dwiwedi
 * @version 2.0.0
 * @since 2025-01-01
 */
public interface FileStorageService {

    /**
     * Stores a file in Cloudinary under the specified folder.
     *
     * @param file      the multipart file to store
     * @param directory folder path in Cloudinary (e.g., "xebia-ums/profiles")
     * @return          Cloudinary secure URL string
     * @throws com.xebia.ums.exception.FileStorageException if upload fails
     */
    String storeFile(MultipartFile file, String directory);

    /**
     * Deletes a file from Cloudinary using its public ID.
     *
     * @param publicId Cloudinary public ID (extracted from URL)
     * @return         true if deletion successful, false otherwise
     */
    boolean deleteFileByPublicId(String publicId);

    /**
     * Validates file extension against allowed types.
     * Allowed: jpg, jpeg, png, webp, gif
     *
     * @param fileName original file name with extension
     * @return         true if extension is allowed
     */
    boolean isValidFileExtension(String fileName);

    /**
     * Generates an optimized responsive image URL.
     *
     * @param cloudinaryUrl original Cloudinary URL
     * @param width         target width in pixels (null for auto)
     * @param height        target height in pixels (null for auto)
     * @param quality       quality setting: "auto", "best", "good", "eco", "low"
     * @return              optimized URL with transformation parameters
     */
    String getOptimizedUrl(String cloudinaryUrl, Integer width, Integer height, String quality);
}

package com.xebia.ums.service.impl;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.xebia.ums.exception.FileStorageException;
import com.xebia.ums.service.FileStorageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * Cloudinary implementation of FileStorageService.
 * Handles file upload, deletion, validation, and URL optimization via Cloudinary API.
 *
 * @author Gs Dwiwedi
 * @version 2.0.0
 * @since 2025-01-01
 */
@Service
@Slf4j
public class CloudinaryFileStorageService implements FileStorageService {

    /** List of allowed file extensions for profile pictures */
    private static final List<String> ALLOWED_EXTENSIONS = Arrays.asList(
            "jpg", "jpeg", "png", "webp", "gif"
    );

    /** Maximum allowed file size in bytes (5MB) */
    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;

    private final Cloudinary cloudinary;

    /**
     * Constructs CloudinaryFileStorageService with credentials from application properties.
     *
     * @param cloudName  Cloudinary cloud name
     * @param apiKey     Cloudinary API key
     * @param apiSecret  Cloudinary API secret
     */
    public CloudinaryFileStorageService(
            @Value("${cloudinary.cloud-name}") String cloudName,
            @Value("${cloudinary.api-key}") String apiKey,
            @Value("${cloudinary.api-secret}") String apiSecret) {
        this.cloudinary = new Cloudinary(ObjectUtils.asMap(
                "cloud_name", cloudName,
                "api_key", apiKey,
                "api_secret", apiSecret,
                "secure", true
        ));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String storeFile(MultipartFile file, String directory) {
        if (file == null || file.isEmpty()) {
            throw new FileStorageException("File is empty or null");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new FileStorageException("File size exceeds the maximum allowed size of 5MB");
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !isValidFileExtension(originalFilename)) {
            throw new FileStorageException("Invalid file type. Allowed: jpg, jpeg, png, webp, gif");
        }

        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> uploadResult = cloudinary.uploader().upload(file.getBytes(),
                    ObjectUtils.asMap(
                            "folder", directory,
                            "resource_type", "image",
                            "transformation", "c_fill,w_400,h_400,q_auto,f_auto"
                    ));

            String secureUrl = (String) uploadResult.get("secure_url");
            log.info("File uploaded successfully to Cloudinary: {}", secureUrl);
            return secureUrl;

        } catch (IOException e) {
            log.error("Failed to upload file to Cloudinary", e);
            throw new FileStorageException("Failed to upload file to Cloudinary", e);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean deleteFileByPublicId(String publicId) {
        if (publicId == null || publicId.isBlank()) {
            return false;
        }

        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> result = cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
            String status = (String) result.get("result");
            boolean success = "ok".equals(status);
            if (success) {
                log.info("File deleted from Cloudinary: {}", publicId);
            } else {
                log.warn("Failed to delete file from Cloudinary: {} — result: {}", publicId, status);
            }
            return success;

        } catch (IOException e) {
            log.error("Error deleting file from Cloudinary: {}", publicId, e);
            return false;
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isValidFileExtension(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            return false;
        }
        String extension = fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase();
        return ALLOWED_EXTENSIONS.contains(extension);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getOptimizedUrl(String cloudinaryUrl, Integer width, Integer height, String quality) {
        if (cloudinaryUrl == null || cloudinaryUrl.isBlank()) {
            return cloudinaryUrl;
        }

        StringBuilder transformation = new StringBuilder();
        if (width != null) transformation.append("w_").append(width).append(",");
        if (height != null) transformation.append("h_").append(height).append(",");
        transformation.append("c_fill,");
        transformation.append("q_").append(quality != null ? quality : "auto").append(",");
        transformation.append("f_auto");

        // Insert transformation into Cloudinary URL
        return cloudinaryUrl.replace("/upload/", "/upload/" + transformation + "/");
    }

    /**
     * Extracts the public ID from a Cloudinary URL.
     *
     * @param cloudinaryUrl the full Cloudinary URL
     * @return              the public ID string
     */
    public String extractPublicId(String cloudinaryUrl) {
        if (cloudinaryUrl == null || cloudinaryUrl.isBlank()) {
            return null;
        }
        // Extract path after /upload/[version]/
        int uploadIndex = cloudinaryUrl.indexOf("/upload/");
        if (uploadIndex == -1) return null;

        String afterUpload = cloudinaryUrl.substring(uploadIndex + 8);
        // Remove version prefix if present (e.g., v1234567890/)
        if (afterUpload.startsWith("v") && afterUpload.contains("/")) {
            afterUpload = afterUpload.substring(afterUpload.indexOf('/') + 1);
        }
        // Remove file extension
        int lastDot = afterUpload.lastIndexOf('.');
        if (lastDot != -1) {
            afterUpload = afterUpload.substring(0, lastDot);
        }
        return afterUpload;
    }
}

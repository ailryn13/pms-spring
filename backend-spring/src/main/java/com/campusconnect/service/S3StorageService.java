package com.campusconnect.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

/**
 * S3 Storage Service - File uploads to AWS S3.
 * 
 * Uses AWS SDK v2 (production-grade, non-deprecated).
 * Only enabled when aws.s3.enabled=true.
 */
@Service
@ConditionalOnProperty(name = "aws.s3.enabled", havingValue = "true", matchIfMissing = false)
@RequiredArgsConstructor
@Slf4j
public class S3StorageService {
    
    private final S3Client s3Client;
    
    @Value("${aws.s3.bucket}")
    private String bucketName;
    
    @Value("${aws.s3.region}")
    private String region;
    
    private static final List<String> ALLOWED_IMAGE_TYPES = List.of(
        "image/jpeg", "image/jpg", "image/png", "image/webp"
    );
    
    private static final List<String> ALLOWED_DOCUMENT_TYPES = List.of(
        "application/pdf"
    );
    
    private static final long MAX_IMAGE_SIZE = 5 * 1024 * 1024; // 5MB
    private static final long MAX_DOCUMENT_SIZE = 10 * 1024 * 1024; // 10MB
    
    /**
     * Upload profile photo to S3.
     */
    public String uploadProfilePhoto(MultipartFile file, String collegeId, Long userId) throws IOException {
        validateFile(file, ALLOWED_IMAGE_TYPES, MAX_IMAGE_SIZE, "profile photo");
        
        String key = String.format("colleges/%s/photos/%s/%s", 
            collegeId, userId, generateFileName(file));
        
        return uploadFile(file, key, "profile photo");
    }
    
    /**
     * Upload resume to S3.
     */
    public String uploadResume(MultipartFile file, String collegeId, Long userId) throws IOException {
        validateFile(file, ALLOWED_DOCUMENT_TYPES, MAX_DOCUMENT_SIZE, "resume");
        
        String key = String.format("colleges/%s/resumes/%s/%s", 
            collegeId, userId, generateFileName(file));
        
        return uploadFile(file, key, "resume");
    }
    
    /**
     * Upload company logo to S3.
     */
    public String uploadCompanyLogo(MultipartFile file, String collegeId, String companyName) throws IOException {
        validateFile(file, ALLOWED_IMAGE_TYPES, MAX_IMAGE_SIZE, "company logo");
        
        String sanitizedCompanyName = companyName.replaceAll("[^a-zA-Z0-9]", "_").toLowerCase();
        String key = String.format("colleges/%s/logos/%s/%s", 
            collegeId, sanitizedCompanyName, generateFileName(file));
        
        return uploadFile(file, key, "company logo");
    }
    
    private String uploadFile(MultipartFile file, String key, String fileType) throws IOException {
        try {
            PutObjectRequest putRequest = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(key)
                .contentType(file.getContentType())
                .contentLength(file.getSize())
                .build();
            
            s3Client.putObject(putRequest, RequestBody.fromBytes(file.getBytes()));
            
            String url = getPublicUrl(key);
            log.info("Uploaded {} to S3: {}", fileType, url);
            
            return url;
            
        } catch (S3Exception e) {
            log.error("Failed to upload {} to S3: {}", fileType, e.getMessage());
            throw new IOException("Failed to upload " + fileType + ": " + e.getMessage());
        }
    }
    
    /**
     * Delete file from S3.
     */
    public void deleteFile(String fileUrl) {
        try {
            String key = extractKeyFromUrl(fileUrl);
            
            DeleteObjectRequest deleteRequest = DeleteObjectRequest.builder()
                .bucket(bucketName)
                .key(key)
                .build();
            
            s3Client.deleteObject(deleteRequest);
            log.info("Deleted file from S3: {}", key);
            
        } catch (S3Exception e) {
            log.error("Failed to delete file from S3: {}", e.getMessage());
        }
    }
    
    private void validateFile(MultipartFile file, List<String> allowedTypes, long maxSize, String fileType) {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("File is empty");
        }
        
        if (!allowedTypes.contains(file.getContentType())) {
            throw new IllegalArgumentException(String.format(
                "Invalid file type for %s. Allowed: %s", fileType, String.join(", ", allowedTypes)));
        }
        
        if (file.getSize() > maxSize) {
            throw new IllegalArgumentException(String.format(
                "File size exceeds maximum allowed size (%d MB) for %s", maxSize / (1024 * 1024), fileType));
        }
    }
    
    private String generateFileName(MultipartFile file) {
        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        return UUID.randomUUID().toString() + extension;
    }
    
    private String getPublicUrl(String key) {
        return String.format("https://%s.s3.%s.amazonaws.com/%s", bucketName, region, key);
    }
    
    private String extractKeyFromUrl(String url) {
        String prefix = String.format("https://%s.s3.%s.amazonaws.com/", bucketName, region);
        if (url.startsWith(prefix)) {
            return url.substring(prefix.length());
        }
        return url;
    }
}

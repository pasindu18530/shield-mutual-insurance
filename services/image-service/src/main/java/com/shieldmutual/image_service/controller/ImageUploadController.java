
package com.shieldmutual.image_service.controller;

import com.shieldmutual.image_service.service.ImageStorageService;
import com.shieldmutual.image_service.service.SqsMessagePublisher;
import com.shieldmutual.image_service.entity.ImageMetadata;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/images")
public class ImageUploadController {

    private static final Logger logger =
            LoggerFactory.getLogger(ImageUploadController.class);
    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;

    private static final Set<String> ALLOWED_TYPES =
            Set.of("image/jpeg", "image/png");

    private final ImageStorageService imageStorageService;
    private final SqsMessagePublisher sqsMessagePublisher;
    private final RestClient restClient = RestClient.create();

    @Value("${services.claim-service.url:}")
    private String claimServiceUrl;

    public ImageUploadController(
            ImageStorageService imageStorageService,
            SqsMessagePublisher sqsMessagePublisher) {
        this.imageStorageService = imageStorageService;
        this.sqsMessagePublisher = sqsMessagePublisher;
    }

    @GetMapping("/claim/{claimId}")
    public ResponseEntity<List<ImageMetadata>> getImagesByClaimId(
            @PathVariable("claimId") String claimId) {
        return ResponseEntity.ok(imageStorageService.getImagesByClaimId(claimId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ImageMetadata> getImageById(@PathVariable("id") UUID id) {
        return imageStorageService.getImageById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping(
        value = "/upload",
        consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<Map<String, Object>> uploadImage(
            @RequestParam("claimId") String claimId,
            @RequestParam("file") MultipartFile file) {

        if (claimId == null || claimId.isBlank()) {
            return errorResponse("Claim ID is required");
        }

        if (claimServiceUrl != null && !claimServiceUrl.isBlank()) {
            String trimmedClaimId = claimId.trim();
            String lookupPath = isUuid(trimmedClaimId)
                    ? "/api/claims/" + trimmedClaimId
                    : "/api/claims/number/" + trimmedClaimId;
            try {
                restClient.get().uri(claimServiceUrl.trim() + lookupPath).retrieve().toBodilessEntity();
            } catch (HttpClientErrorException.NotFound ex) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("status", "REJECTED", "error", "Claim not found: " + trimmedClaimId));
            } catch (RestClientException ex) {
                return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                        .body(Map.of("status", "FAILED", "error", "Unable to verify claim with Claim Service"));
            }
        }

        if (file == null || file.isEmpty()) {
            return errorResponse("Please upload an image");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            return errorResponse("Image size must not exceed 5 MB");
        }

        String contentType = file.getContentType();

        if (contentType == null || !ALLOWED_TYPES.contains(contentType)) {
            return errorResponse("Only JPEG and PNG images are allowed");
        }

        try {
            if (!hasValidImageSignature(file)) {
                return errorResponse("Invalid image file content");
            }

            ImageMetadata metadata = imageStorageService.uploadImage(claimId, file);

            String queueMessageId;
            try {
                queueMessageId = sqsMessagePublisher.publishImageUploaded(metadata);
            } catch (RuntimeException queueException) {
                logger.error("Image saved to S3 and RDS, but SQS publishing failed",
                        queueException);
                return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                        .body(Map.of(
                            "status", "UPLOADED_QUEUE_FAILED",
                            "metadataId", metadata.getId().toString(),
                            "s3Key", metadata.getS3Key(),
                            "message", "Image uploaded successfully, but processing could not be queued"
                        ));
            }

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(Map.of(
                        "service", "Image Management Service",
                        "claimId", metadata.getClaimId(),
                        "fileName", metadata.getOriginalFileName() == null
                                ? "unknown" : metadata.getOriginalFileName(),
                        "contentType", metadata.getContentType(),
                        "fileSize", metadata.getFileSize(),
                        "bucketName", metadata.getBucketName(),
                        "s3Key", metadata.getS3Key(),
                        "status", "QUEUED",
                        "queueMessageId", queueMessageId,
                        "message", "Image uploaded to S3 and queued for asynchronous processing"
                    ));

        } catch (IOException exception) {
            return errorResponse("Unable to read uploaded image");
        } catch (RuntimeException exception) {
            logger.error("Image upload failed while storing the image or metadata",
                    exception);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of(
                        "status", "FAILED",
                        "error", "Image upload to cloud storage failed"
                    ));
        }
    }

    private boolean hasValidImageSignature(MultipartFile file)
            throws IOException {

        byte[] bytes = file.getBytes();

        // JPEG signature: FF D8 FF
        boolean isJpeg =
                bytes.length >= 3 &&
                (bytes[0] & 0xFF) == 0xFF &&
                (bytes[1] & 0xFF) == 0xD8 &&
                (bytes[2] & 0xFF) == 0xFF;

        // PNG signature: 89 50 4E 47 0D 0A 1A 0A
        byte[] pngSignature = {
                (byte) 0x89, 0x50, 0x4E, 0x47,
                0x0D, 0x0A, 0x1A, 0x0A
        };

        boolean isPng = bytes.length >= pngSignature.length;

        if (isPng) {
            for (int i = 0; i < pngSignature.length; i++) {
                if (bytes[i] != pngSignature[i]) {
                    isPng = false;
                    break;
                }
            }
        }

        return ("image/jpeg".equals(file.getContentType()) && isJpeg)
                || ("image/png".equals(file.getContentType()) && isPng);
    }

    private ResponseEntity<Map<String, Object>> errorResponse(
            String message) {

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Map.of(
                    "status", "REJECTED",
                    "error", message
                ));
    }

    private boolean isUuid(String value) {
        try {
            UUID.fromString(value);
            return true;
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }
}

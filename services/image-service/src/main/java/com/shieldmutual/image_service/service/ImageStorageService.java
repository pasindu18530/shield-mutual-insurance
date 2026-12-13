
package com.shieldmutual.image_service.service;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.shieldmutual.image_service.entity.ImageMetadata;
import com.shieldmutual.image_service.repository.ImageMetadataRepository;

import software.amazon.awssdk.awscore.exception.AwsServiceException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;

@Service
public class ImageStorageService {

    private static final Logger logger =
            LoggerFactory.getLogger(ImageStorageService.class);
    private final S3Client s3Client;
    private final ImageMetadataRepository imageMetadataRepository;

    @Value("${aws.s3.bucket-name}")
    private String bucketName;

    public ImageStorageService(
            S3Client s3Client,
            ImageMetadataRepository imageMetadataRepository) {
        this.s3Client = s3Client;
        this.imageMetadataRepository = imageMetadataRepository;
    }

    public ImageMetadata uploadImage(String claimId, MultipartFile file)
            throws IOException {

        String extension = file.getContentType().equals("image/png")
                ? "png" : "jpg";

        String objectKey = "claims/" + claimId + "/"
                + UUID.randomUUID() + "." + extension;

        PutObjectRequest request = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(objectKey)
                .contentType(file.getContentType())
                .build();

        try {
            s3Client.putObject(
                    request,
                    RequestBody.fromInputStream(
                            file.getInputStream(),
                            file.getSize()
                    )
            );
        } catch (AwsServiceException exception) {
            logger.error("S3 upload failed (AWS status={}, errorCode={})",
                    exception.statusCode(), exception.awsErrorDetails() == null
                            ? "unknown" : exception.awsErrorDetails().errorCode(),
                    exception);
            throw exception;
        } catch (SdkException exception) {
            logger.error("S3 upload failed before receiving an AWS response",
                    exception);
            throw exception;
        }

        ImageMetadata metadata = new ImageMetadata();
        metadata.setClaimId(claimId);
        metadata.setOriginalFileName(file.getOriginalFilename());
        metadata.setContentType(file.getContentType());
        metadata.setFileSize(file.getSize());
        metadata.setBucketName(bucketName);
        metadata.setS3Key(objectKey);
        metadata.setUploadedAt(java.time.Instant.now());

        try {
            return imageMetadataRepository.save(metadata);
        } catch (DataAccessException exception) {
            logger.error("S3 upload succeeded but saving image metadata failed",
                    exception);
            try {
                s3Client.deleteObject(DeleteObjectRequest.builder()
                        .bucket(bucketName)
                        .key(objectKey)
                        .build());
            } catch (SdkException cleanupException) {
                logger.error("Could not remove the S3 object after metadata save failed",
                        cleanupException);
            }
            throw exception;
        }

    }

    public List<ImageMetadata> getImagesByClaimId(String claimId) {
        return imageMetadataRepository.findByClaimIdOrderByUploadedAtDesc(claimId.trim());
    }

    public Optional<ImageMetadata> getImageById(UUID id) {
        return imageMetadataRepository.findById(id);
    }
}

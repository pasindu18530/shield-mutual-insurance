
package com.shieldmutual.image_service.entity;


import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "image_metadata")
public class ImageMetadata {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String claimId;
    private String originalFileName;
    private String contentType;
    private long fileSize;
    private String bucketName;

    @Column(unique = true)
    private String s3Key;

    private Instant uploadedAt;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getClaimId() { return claimId; }
    public void setClaimId(String claimId) { this.claimId = claimId; }

    public String getOriginalFileName() { return originalFileName; }
    public void setOriginalFileName(String name) { this.originalFileName = name; }

    public String getContentType() { return contentType; }
    public void setContentType(String type) { this.contentType = type; }

    public long getFileSize() { return fileSize; }
    public void setFileSize(long size) { this.fileSize = size; }

    public String getBucketName() { return bucketName; }
    public void setBucketName(String bucket) { this.bucketName = bucket; }

    public String getS3Key() { return s3Key; }
    public void setS3Key(String key) { this.s3Key = key; }

    public Instant getUploadedAt() { return uploadedAt; }
    public void setUploadedAt(Instant time) { this.uploadedAt = time; }
}

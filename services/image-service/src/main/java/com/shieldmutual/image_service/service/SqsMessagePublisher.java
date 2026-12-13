package com.shieldmutual.image_service.service;

import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shieldmutual.image_service.entity.ImageMetadata;

import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;

@Service
public class SqsMessagePublisher {

    private final SqsClient sqsClient;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final String queueUrl;

    public SqsMessagePublisher(
            @Value("${SQS_QUEUE_URL}") String queueUrl,
            @Value("${AWS_REGION:ap-southeast-2}") String region) {

        this.queueUrl = queueUrl;

        this.sqsClient = SqsClient.builder()
                .region(Region.of(region))
                .credentialsProvider(DefaultCredentialsProvider.create())
                .build();
    }

    public String publishImageUploaded(ImageMetadata metadata) {
        try {
            Map<String, Object> message = Map.of(
                    "eventType", "IMAGE_UPLOADED",
                    "metadataId", metadata.getId().toString(),
                    "claimId", metadata.getClaimId(),
                    "bucketName", metadata.getBucketName(),
                    "s3Key", metadata.getS3Key(),
                    "contentType", metadata.getContentType(),
                    "fileSize", metadata.getFileSize()
            );

            String messageBody = objectMapper.writeValueAsString(message);

            return sqsClient.sendMessage(
                    SendMessageRequest.builder()
                            .queueUrl(queueUrl)
                            .messageBody(messageBody)
                            .build()
            ).messageId();

        } catch (Exception exception) {
            throw new RuntimeException(
                    "Failed to publish image processing message to SQS",
                    exception
            );
        }
    }
}

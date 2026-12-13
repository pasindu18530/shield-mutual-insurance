package com.shieldmutual.image_service.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.*;

@Service
public class SqsMessageConsumer {

    private static final Logger logger =
            LoggerFactory.getLogger(SqsMessageConsumer.class);

    private final SqsClient sqsClient;
    private final String queueUrl;

    public SqsMessageConsumer(
            @Value("${SQS_QUEUE_URL}") String queueUrl,
            @Value("${AWS_REGION:ap-southeast-2}") String region) {

        this.queueUrl = queueUrl;

        this.sqsClient = SqsClient.builder()
                .region(Region.of(region))
                .credentialsProvider(DefaultCredentialsProvider.create())
                .build();
    }

    @Scheduled(fixedDelay = 5000)
    public void consumeMessages() {
        try {
            ReceiveMessageResponse response = sqsClient.receiveMessage(
                    ReceiveMessageRequest.builder()
                            .queueUrl(queueUrl)
                            .maxNumberOfMessages(5)
                            .waitTimeSeconds(2)
                            .build()
            );

            for (Message message : response.messages()) {
                try {
                    logger.info("SQS MESSAGE RECEIVED: {}", message.body());

                    // Acknowledge successful demonstration processing.
                    sqsClient.deleteMessage(
                            DeleteMessageRequest.builder()
                                    .queueUrl(queueUrl)
                                    .receiptHandle(message.receiptHandle())
                                    .build()
                    );

                    logger.info("SQS MESSAGE PROCESSED AND DELETED: {}",
                            message.messageId());

                } catch (Exception e) {
                    logger.error("Failed to process SQS message: {}",
                            message.messageId(), e);
                }
            }

        } catch (Exception e) {
            logger.error("SQS polling failed", e);
        }
    }
}

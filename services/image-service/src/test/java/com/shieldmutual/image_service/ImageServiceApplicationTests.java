package com.shieldmutual.image_service;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import software.amazon.awssdk.services.s3.S3Client;
import com.shieldmutual.image_service.service.SqsMessagePublisher;
import com.shieldmutual.image_service.service.SqsMessageConsumer;

@SpringBootTest
class ImageServiceApplicationTests {

	@MockitoBean
	private S3Client s3Client;

	@Test
	void contextLoads() {
	}

}

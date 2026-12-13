package com.shieldmutual.image_service.controller;

import com.shieldmutual.image_service.entity.ImageMetadata;
import com.shieldmutual.image_service.service.ImageStorageService;
import com.shieldmutual.image_service.service.SqsMessagePublisher;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest({HealthController.class, ImageUploadController.class})
class ImageControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ImageStorageService imageStorageService;

    @MockitoBean
    private SqsMessagePublisher sqsMessagePublisher;

    @Test
    void healthEndpoint_returnsUp() throws Exception {
        mockMvc.perform(get("/api/images/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void getImagesByClaimId_returnsMetadataList() throws Exception {
        UUID id = UUID.randomUUID();
        ImageMetadata metadata = new ImageMetadata();
        metadata.setId(id);
        metadata.setClaimId("CLM-2026-001");
        metadata.setOriginalFileName("damage.jpg");
        metadata.setContentType("image/jpeg");
        metadata.setFileSize(1024L);
        metadata.setBucketName("shield-mutual-image-storage-mp");
        metadata.setS3Key("claims/CLM-2026-001/test.jpg");
        metadata.setUploadedAt(Instant.now());

        when(imageStorageService.getImagesByClaimId("CLM-2026-001")).thenReturn(List.of(metadata));

        mockMvc.perform(get("/api/images/claim/CLM-2026-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].claimId").value("CLM-2026-001"));
    }

    @Test
    void getImageById_whenNotFound_returns404() throws Exception {
        UUID id = UUID.randomUUID();
        when(imageStorageService.getImageById(id)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/images/{id}", id))
                .andExpect(status().isNotFound());
    }
}

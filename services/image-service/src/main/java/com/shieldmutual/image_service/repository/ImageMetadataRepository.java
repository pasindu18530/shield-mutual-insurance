
package com.shieldmutual.image_service.repository;

import com.shieldmutual.image_service.entity.ImageMetadata;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface ImageMetadataRepository
        extends JpaRepository<ImageMetadata, UUID> {
}

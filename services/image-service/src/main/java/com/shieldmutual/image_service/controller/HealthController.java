

package com.shieldmutual.image_service.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class HealthController {

    @GetMapping("/api/images/health")
    public Map<String, String> healthCheck() {
        return Map.of(
            "service", "Image Management Service",
            "status", "UP",
            "message", "Image Service is running successfully"
        );
    }
}

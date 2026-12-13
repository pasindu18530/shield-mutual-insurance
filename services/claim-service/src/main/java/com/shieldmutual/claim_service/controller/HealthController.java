package com.shieldmutual.claim_service.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
public class HealthController {

    @GetMapping("/api/claims/health")
    public ResponseEntity<Map<String, String>> healthCheck() {
        Map<String, String> response = new LinkedHashMap<>();
        response.put("service", "claim-service");
        response.put("serviceName", "Claim Management Service");
        response.put("status", "UP");
        response.put("message", "Claim Management Microservice is running successfully");
        return ResponseEntity.ok(response);
    }
}

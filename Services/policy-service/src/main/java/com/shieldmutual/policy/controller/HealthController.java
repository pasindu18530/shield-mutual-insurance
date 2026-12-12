
package com.shieldmutual.policy.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
public class HealthController {

    @GetMapping("/api/policies/health")
    public Map<String, String> health() {

        Map<String, String> response = new LinkedHashMap<>();

        response.put("service", "Policy Management Service");
        response.put("status", "UP");
        response.put("message", "Policy Service is running successfully");

        return response;
    }
}


package com.shieldmutual.policy.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;


// Marks this class as a REST controller to handle API requests
@RestController
public class HealthController {

     // Handles HTTP GET requests sent to /api/policies/health
    @GetMapping("/api/policies/health")
    public Map<String, String> health() {

         // Creates a map to store the health check response
        Map<String, String> response = new LinkedHashMap<>();

        // Adds the service name to the response
        response.put("service", "Policy Management Service");
        // Indicates that the service is currently running
        response.put("status", "UP");
        // Adds a message confirming that the policy service is running successfully
        response.put("message", "Policy Service is running successfully");

        // Returns the response as JSON
        return response;
    }
}

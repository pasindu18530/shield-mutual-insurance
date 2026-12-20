
package com.shieldmutual.policy.controller;

import com.shieldmutual.policy.entity.Policy;
import com.shieldmutual.policy.service.PolicyService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Marks this class as a REST controller to handle HTTP requests and return JSON responses
@RestController
// Defines the common URL path for all endpoints in this controller
@RequestMapping("/api/policies")
// Allows requests from any frontend origin (Cross-Origin Resource Sharing)
@CrossOrigin(origins = "*")
public class PolicyController {

     // Declares the PolicyService dependency
    private final PolicyService policyService;

     // Constructor injection to initialize the PolicyService object
    public PolicyController(PolicyService policyService) {
        this.policyService = policyService;
    }

     // Handles GET requests to retrieve all policies
    @GetMapping
    public List<Policy> getAllPolicies() {
        // Calls the service layer to retrieve all policy records
        return policyService.getAllPolicies();
    }

     // Handles GET requests to retrieve a specific policy using its ID
    @GetMapping("/{id}")
    public Policy getPolicyById(@PathVariable Long id) {
        // Passes the policy ID to the service layer and returns the matching policy
        return policyService.getPolicyById(id);
    }

    // Handles POST requests to create a new policy
    @PostMapping
    public ResponseEntity<Policy> createPolicy(@Valid @RequestBody Policy policy) {
        // Calls the service layer to save the new policy
        Policy created = policyService.createPolicy(policy);
        // Returns the created policy with HTTP status 201 (Created)
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // Handles PUT requests to update an existing policy using its ID
    @PutMapping("/{id}")
    public Policy updatePolicy(
            @PathVariable Long id,
            // Receives the updated policy details from the request body and validates them
            @Valid @RequestBody Policy policy) {
        return policyService.updatePolicy(id, policy);
    }

    // Handles DELETE requests to remove a policy using its ID
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePolicy(@PathVariable Long id) {
        // Calls the service layer to delete the selected policy
        policyService.deletePolicy(id);
         // Returns HTTP status 204 (No Content) after successful deletion
        return ResponseEntity.noContent().build();
    }
}

package com.shieldmutual.claim_service.entity;

import com.shieldmutual.claim_service.exception.InvalidClaimStatusException;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public enum ClaimStatus {
    SUBMITTED,
    UNDER_REVIEW,
    APPROVED,
    REJECTED,
    SETTLED;

    private static final List<String> ALLOWED_NAMES = Arrays.stream(values())
            .map(Enum::name)
            .toList();

    public static boolean isValid(String value) {
        if (value == null || value.isBlank()) {
            return false;
        }
        String normalized = value.trim().toUpperCase(Locale.ROOT);
        return ALLOWED_NAMES.contains(normalized);
    }

    public static String normalizeAndValidate(String value) {
        if (value == null || value.isBlank()) {
            throw new InvalidClaimStatusException(
                    "Claim status is required. Allowed statuses: " + String.join(", ", ALLOWED_NAMES)
            );
        }
        String normalized = value.trim().toUpperCase(Locale.ROOT);
        if (!ALLOWED_NAMES.contains(normalized)) {
            throw new InvalidClaimStatusException(
                    "Invalid claim status '" + value.trim() + "'. Allowed statuses: "
                            + String.join(", ", ALLOWED_NAMES)
            );
        }
        return normalized;
    }

    public static List<String> allowedValues() {
        return ALLOWED_NAMES;
    }
}

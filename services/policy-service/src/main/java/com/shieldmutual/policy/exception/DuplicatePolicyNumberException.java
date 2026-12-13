package com.shieldmutual.policy.exception;

public class DuplicatePolicyNumberException extends RuntimeException {
    public DuplicatePolicyNumberException(String policyNumber) {
        super("Policy number already exists: " + policyNumber);
    }
}

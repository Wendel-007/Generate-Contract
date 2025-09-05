package com.contract_generator.api.exception;

public class SignerConflictException extends RuntimeException {
    private final String email;
    private final String existingName;
    private final String attemptedName;
    
    public SignerConflictException(String email, String existingName, String attemptedName) {
        super("Conflito de signatário com email: " + email);
        this.email = email;
        this.existingName = existingName;
        this.attemptedName = attemptedName;
    }
    
    public String getEmail() { return email; }
    public String getExistingName() { return existingName; }
    public String getAttemptedName() { return attemptedName; }
}
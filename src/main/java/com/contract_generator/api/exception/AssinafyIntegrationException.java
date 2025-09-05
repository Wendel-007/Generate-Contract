package com.contract_generator.api.exception;

public class AssinafyIntegrationException extends RuntimeException {
    private final ErrorCode errorCode;
    
    public AssinafyIntegrationException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }
    
    public AssinafyIntegrationException(ErrorCode errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }
    
    public ErrorCode getErrorCode() { return errorCode; }
}
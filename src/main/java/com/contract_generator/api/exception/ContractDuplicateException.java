package com.contract_generator.api.exception;

public class ContractDuplicateException extends RuntimeException {
    public ContractDuplicateException(String message) {
        super(message);
    }
    
    public ContractDuplicateException(String message, Throwable cause) {
        super(message, cause);
    }
}
package com.contract_generator.api.exception;

public class ContractNotFoundException extends RuntimeException {
    public ContractNotFoundException(String message) {
        super(message);
    }
    
    public ContractNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
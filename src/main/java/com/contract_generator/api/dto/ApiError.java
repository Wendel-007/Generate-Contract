package com.contract_generator.api.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDateTime;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiError {
    private LocalDateTime timestamp;
    private String error;
    private String code;
    private String message;
    private Map<String, Object> details;
    
    public ApiError(String error, String code, String message) {
        this.timestamp = LocalDateTime.now();
        this.error = error;
        this.code = code;
        this.message = message;
    }
    
    public ApiError(String error, String code, String message, Map<String, Object> details) {
        this(error, code, message);
        this.details = details;
    }
    
    // Getters
    public LocalDateTime getTimestamp() { return timestamp; }
    public String getError() { return error; }
    public String getCode() { return code; }
    public String getMessage() { return message; }
    public Map<String, Object> getDetails() { return details; }
}
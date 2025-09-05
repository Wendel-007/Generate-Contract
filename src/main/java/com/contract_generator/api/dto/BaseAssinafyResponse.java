package com.contract_generator.api.dto;

public interface BaseAssinafyResponse {
    Object getData(); 
    Error[] getErrors();
    
    interface Error {
        String getTitle();
        String getDetail();
    }
}
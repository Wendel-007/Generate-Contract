package com.contract_generator.api.dto;

import java.util.List;
import java.util.Map;

public class AssinafyDocumentListResponse implements BaseAssinafyResponse {
    private List<Map<String, Object>> data;
    private Error[] errors;
    
    public List<Map<String, Object>> getData() {
        return data;
    }

    public void setData(List<Map<String, Object>> data) {
        this.data = data;
    }

    public Error[] getErrors() {
        return errors;
    }

    public void setErrors(Error[] errors) {
        this.errors = errors;
    }
    
    public static class Error implements BaseAssinafyResponse.Error {
        private String title;
        private String detail;
        
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getDetail() { return detail; }
        public void setDetail(String detail) { this.detail = detail; }
    }
}
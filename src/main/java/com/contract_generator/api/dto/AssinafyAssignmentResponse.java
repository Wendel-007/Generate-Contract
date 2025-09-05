package com.contract_generator.api.dto;

public class AssinafyAssignmentResponse implements BaseAssinafyResponse {
    private AssignmentData data;
    private Error[] errors;
    
    public AssignmentData getData() {
        return data;
    }

    public void setData(AssignmentData data) {
        this.data = data;
    }

    public Error[] getErrors() {
        return errors;
    }

    public void setErrors(Error[] errors) {
        this.errors = errors;
    }
    
    public static class AssignmentData {
        private String id;
        private String status;
        private String document_id;
        
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        public String getStatus() { return status; }
        public String getDocument_id() { return document_id; }
        public void setDocument_id(String document_id) { this.document_id = document_id; }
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
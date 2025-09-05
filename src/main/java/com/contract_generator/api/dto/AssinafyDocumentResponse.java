package com.contract_generator.api.dto;

public class AssinafyDocumentResponse implements BaseAssinafyResponse {
    private DocumentData data;
    private Error[] errors;
    
    public DocumentData getData() {
        return data;
    }

    public void setData(DocumentData data) {
        this.data = data;
    }

    public Error[] getErrors() {
        return errors;
    }
    
    public void setErrors(Error[] errors) {
        this.errors = errors;
    }

  
    
    public static class DocumentData {
        private String id;
        private String name;
        
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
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
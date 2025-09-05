package com.contract_generator.api.dto;

import java.util.List;

public class AssinafySignersResponse implements BaseAssinafyResponse {
    private List<SignerData> data;
    private Error[] errors;
    
    public List<SignerData> getData() {
        return data;
    }

    public void setData(List<SignerData> data) {
        this.data = data;
    }

    public Error[] getErrors() {
        return errors;
    }

    public void setErrors(Error[] errors) {
        this.errors = errors;
    }
    
    public static class SignerData {
        private String id;
        private String full_name;
        private String email;
        private Boolean has_accepted_terms;
        
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        public String getFull_name() { return full_name; }
        public void setFull_name(String full_name) { this.full_name = full_name; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public Boolean getHas_accepted_terms() { return has_accepted_terms; }
        public void setHas_accepted_terms(Boolean has_accepted_terms) { this.has_accepted_terms = has_accepted_terms; }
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
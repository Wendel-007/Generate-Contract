package com.contract_generator.api.exception;

public enum ErrorCode {
   
    SIGNER_EMAIL_CONFLICT("SIGNER_EMAIL_CONFLICT", "Conflito de email de signatário"),
    SIGNER_NOT_FOUND("SIGNER_NOT_FOUND", "Signatário não encontrado"),
    

    ASSINAFY_INTEGRATION_FAILED("ASSINAFY_INTEGRATION_FAILED", "Falha na integração com Assinafy"),
    ASSINAFY_DOCUMENT_CREATION_FAILED("ASSINAFY_DOCUMENT_CREATION_FAILED", "Falha ao criar documento"),
    ASSINAFY_SIGNER_CREATION_FAILED("ASSINAFY_SIGNER_CREATION_FAILED", "Falha ao criar signatário"),
    ASSINAFY_ASSIGNMENT_CREATION_FAILED("ASSINAFY_ASSIGNMENT_CREATION_FAILED", "Falha ao criar associação"),
    
   
    CONTRACT_DUPLICATE("CONTRACT_DUPLICATE", "Contrato duplicado"),
    CONTRACT_NOT_FOUND("CONTRACT_NOT_FOUND", "Contrato não encontrado"),
    

    VALIDATION_ERROR("VALIDATION_ERROR", "Erro de validação"),
    

    INTERNAL_ERROR("INTERNAL_ERROR", "Erro interno do servidor");
    
    private final String code;
    private final String description;
    
    ErrorCode(String code, String description) {
        this.code = code;
        this.description = description;
    }
    
    public String getCode() { return code; }
    public String getDescription() { return description; }
}
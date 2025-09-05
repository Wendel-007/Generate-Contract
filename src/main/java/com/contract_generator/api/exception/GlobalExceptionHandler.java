package com.contract_generator.api.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import com.contract_generator.api.dto.ApiError;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(SignerConflictException.class)
    public ResponseEntity<ApiError> handleSignerConflict(SignerConflictException ex, WebRequest request) {
        Map<String, Object> details = new HashMap<>();
        details.put("email", ex.getEmail());
        details.put("existingName", ex.getExistingName());
        details.put("attemptedName", ex.getAttemptedName());
        
        ApiError apiError = new ApiError(
            "Conflito de dados na plataforma de assinatura",
            ErrorCode.SIGNER_EMAIL_CONFLICT.getCode(),
            ex.getMessage(),
            details
        );
        
        return new ResponseEntity<>(apiError, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(AssinafyIntegrationException.class)
    public ResponseEntity<ApiError> handleAssinafyIntegration(AssinafyIntegrationException ex, WebRequest request) {
        ApiError apiError = new ApiError(
            "Falha na integração com plataforma de assinatura",
            ex.getErrorCode().getCode(),
            ex.getMessage()
        );
        
        return new ResponseEntity<>(apiError, HttpStatus.FAILED_DEPENDENCY);
    }

    @ExceptionHandler(ContractDuplicateException.class)
    public ResponseEntity<ApiError> handleContractDuplicate(ContractDuplicateException ex, WebRequest request) {
        ApiError apiError = new ApiError(
            "Contrato duplicado",
            ErrorCode.CONTRACT_DUPLICATE.getCode(),
            ex.getMessage()
        );
        
        return new ResponseEntity<>(apiError, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidationExceptions(MethodArgumentNotValidException ex, WebRequest request) {
        Map<String, String> errors = ex.getBindingResult()
            .getFieldErrors()
            .stream()
            .collect(Collectors.toMap(
                fieldError -> fieldError.getField(),
                fieldError -> fieldError.getDefaultMessage()
            ));
        
        ApiError apiError = new ApiError(
            "Erro de validação",
            ErrorCode.VALIDATION_ERROR.getCode(),
            "Dados de entrada inválidos",
            Map.of("validationErrors", errors)
        );
        
        return new ResponseEntity<>(apiError, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleGenericException(Exception ex, WebRequest request) {
        ApiError apiError = new ApiError(
            "Erro interno do servidor",
            ErrorCode.INTERNAL_ERROR.getCode(),
            "Ocorreu um erro inesperado"
        );
        
        return new ResponseEntity<>(apiError, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(ContractNotFoundException.class)
    public ResponseEntity<ApiError> handleContractNotFound(ContractNotFoundException ex, WebRequest request) {
        ApiError apiError = new ApiError(
            "Contrato não encontrado",
            ErrorCode.CONTRACT_NOT_FOUND.getCode(),
            ex.getMessage()
        );
        
        return new ResponseEntity<>(apiError, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiError> handleIllegalArgument(IllegalArgumentException ex, WebRequest request) {
        ApiError apiError = new ApiError(
            "Dados inválidos",
            ErrorCode.VALIDATION_ERROR.getCode(),
            ex.getMessage()
        );
        
        return new ResponseEntity<>(apiError, HttpStatus.BAD_REQUEST);
    }
}
package com.contract_generator.api.util;

import com.contract_generator.api.dto.BaseAssinafyResponse;
import org.springframework.http.ResponseEntity;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ResponseValidator {
    
    private static final Logger logger = LoggerFactory.getLogger(ResponseValidator.class);
    private static final ObjectMapper objectMapper = new ObjectMapper();

    public static <T extends BaseAssinafyResponse> void validateResponse(
            ResponseEntity<T> response, String operation) {
        
        logger.info("=== VALIDATING RESPONSE for {} ===", operation);
        logger.info("Status: {}", response.getStatusCode());
        
        if (response.getBody() != null) {
            try {
                String responseJson = objectMapper.writeValueAsString(response.getBody());
                logger.info("Response Body: {}", responseJson);
            } catch (Exception e) {
                logger.info("Response Body: {}", response.getBody().toString());
            }
        } else {
            logger.info("Response Body: NULL");
        }

        if (!response.getStatusCode().is2xxSuccessful()) {
            throw new RuntimeException("Falha ao " + operation + ": " + response.getStatusCode());
        }

        if (response.getBody() == null) {
            throw new RuntimeException("Resposta vazia ao " + operation);
        }

        T body = response.getBody();
        
        if (body.getData() == null) {
            throw new RuntimeException("Dados não encontrados na resposta ao " + operation);
        }

        if (body.getErrors() != null && body.getErrors().length > 0) {
            String errorMessage = "Erros no " + operation + ": ";
            for (BaseAssinafyResponse.Error error : body.getErrors()) {
                errorMessage += error.getTitle() + " - " + error.getDetail() + "; ";
            }
            throw new RuntimeException(errorMessage);
        }

        logger.info("✅ Response validation successful for {}", operation);
    }

}
package com.contract_generator.api.service;

import com.contract_generator.api.config.AssinafyConfig;
import com.contract_generator.api.dto.ContractDTO;
import com.contract_generator.api.exception.AssinafyIntegrationException;
import com.contract_generator.api.exception.ErrorCode;
import com.contract_generator.api.exception.SignerConflictException;
import com.contract_generator.api.dto.AssinafyDocumentResponse;
import com.contract_generator.api.dto.AssinafyAssignmentResponse;
import com.contract_generator.api.dto.AssinafySignerResponse;
import com.contract_generator.api.dto.AssinafySignersResponse;
import com.contract_generator.api.util.ResponseValidator;
import com.contract_generator.api.dto.AssinafyDocumentListResponse;
import com.contract_generator.api.dto.AssinafyDocumentDetailResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import java.util.function.Supplier;

import java.util.List;
import java.util.Map;

@Service
public class AssinafyService {

    private static final Logger logger = LoggerFactory.getLogger(AssinafyService.class);

    private final RestTemplate restTemplate;
    private final AssinafyConfig assinafyConfig;
    private final PdfService pdfService;

    @Autowired
    public AssinafyService(RestTemplate restTemplate,
                          AssinafyConfig assinafyConfig,
                          PdfService pdfService) {
        this.restTemplate = restTemplate;
        this.assinafyConfig = assinafyConfig;
        this.pdfService = pdfService;
    }


    private void logRequest(String url, HttpMethod method, HttpHeaders headers, Object body) {
    logger.info("=== ASSINAFY REQUEST ===");
    logger.info("URL: {}", url);
    logger.info("Method: {}", method);
    logger.info("Headers: {}", headers);
    if (body != null) {
        logger.info("Body: {}", body.toString());
    }
}

    public String createDocumentInAssinafy(ContractDTO contractDTO) {
        return executeWithErrorHandling("criar documento no Assinafy", () -> {
            byte[] bytePdf = pdfService.generateContractPdf(contractDTO);
            String documentName = generateDocumentName(contractDTO);
            
            String documentId = createDocument(documentName, bytePdf);
            
            String contractorId = getOrCreateSigner(
                contractDTO.contractorFullName(),  
                contractDTO.contractorEmail());    

            String contractedId = getOrCreateSigner(
                contractDTO.contractedFullName(),   
                contractDTO.contractedEmail());    
            
            createAssignment(documentId, List.of(contractorId, contractedId));
            
            return documentId;
        });
    }

    private String createDocument(String documentName, byte[] arquivoBytes) {
        String endpoint = String.format("/accounts/%s/documents", assinafyConfig.getWorkspaceId());
        String apiUrl = buildApiUrl(endpoint);
        
        HttpHeaders headers = createHeaders(MediaType.MULTIPART_FORM_DATA);
        MultiValueMap<String, Object> body = createMultipartBody(documentName, arquivoBytes);

        logRequest(apiUrl, HttpMethod.POST, headers, "Multipart file: " + documentName);
        
        ResponseEntity<AssinafyDocumentResponse> response = restTemplate.exchange(
            buildApiUrl(endpoint), HttpMethod.POST, 
            new HttpEntity<>(body, headers), 
            AssinafyDocumentResponse.class);
        
        ResponseValidator.validateResponse(response, "criar documento");
        return response.getBody().getData().getId();
    }

    private HttpHeaders createHeaders(MediaType mediaType) {
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-Api-Key", assinafyConfig.getApiKey());
        if (mediaType != null) {
            headers.setContentType(mediaType);
        }
        return headers;
    }

    private MultiValueMap<String, Object> createMultipartBody(String documentName, byte[] arquivoBytes) {
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", new ByteArrayResource(arquivoBytes) {
            @Override
            public String getFilename() {
                return documentName + ".pdf";
            }
        });
        return body;
    }

    private String createSigner(String name, String email) {
        String endpoint = String.format("/accounts/%s/signers", assinafyConfig.getWorkspaceId());
        String apiUrl = buildApiUrl(endpoint);
        
        HttpHeaders headers = createHeaders(MediaType.APPLICATION_JSON);
        Map<String, Object> requestBody = Map.of("full_name", name, "email", email);

        logRequest(apiUrl, HttpMethod.POST, headers, requestBody);
        
        ResponseEntity<AssinafySignerResponse> response = restTemplate.exchange(
            apiUrl, HttpMethod.POST,
            new HttpEntity<>(requestBody, headers),
            AssinafySignerResponse.class);
        
        ResponseValidator.validateResponse(response, "criar signatário");
        
        return response.getBody().getData().getId();
    }
 
    private void createAssignment(String documentId, List<String> signerIds) {
        String endpoint = String.format("/documents/%s/assignments", documentId);
        String apiUrl = buildApiUrl(endpoint);

        HttpHeaders headers = createHeaders(MediaType.APPLICATION_JSON);
        Map<String, Object> requestBody = Map.of(
            "signer_ids", signerIds,
            "method", "virtual"
        );

        logRequest(apiUrl, HttpMethod.POST, headers, requestBody);
        
        ResponseEntity<AssinafyAssignmentResponse> response = restTemplate.exchange(
            apiUrl, HttpMethod.POST,
            new HttpEntity<>(requestBody, headers),
            AssinafyAssignmentResponse.class);
        
        ResponseValidator.validateResponse(response, "criar associação");
        
        logger.info("Associação criada com sucesso. ID: {}", response.getBody().getData().getId());
    }

    private String generateDocumentName(ContractDTO contractDTO) {
        String contractorName = contractDTO.contractorFullName().replaceAll("[^a-zA-Z0-9]", "-");
        String contractedName = contractDTO.contractedFullName().replaceAll("[^a-zA-Z0-9]", "-");
        return "Contrato-" + contractorName + "-" + contractedName;
    }

    public Map<String, Object> getDocumentStatus(String documentId) {
        return executeWithErrorHandling("consultar status do documento", () -> {
            String endpoint = String.format("/documents/%s", documentId);
            String apiUrl = buildApiUrl(endpoint);
            
            HttpHeaders headers = createHeaders(null);
            logRequest(apiUrl, HttpMethod.GET, headers, null);
            
            ResponseEntity<AssinafyDocumentDetailResponse> response = restTemplate.exchange(
                apiUrl, HttpMethod.GET,
                new HttpEntity<>(headers),
                AssinafyDocumentDetailResponse.class
            );
            
            ResponseValidator.validateResponse(response, "consultar status do documento");
            return response.getBody().getData();
        });
    }

    public List<Map<String, Object>> getAllWorkspaceDocuments() {
        return executeWithErrorHandling("listar todos documentos do workspace", () -> {
            String endpoint = String.format("/accounts/%s/documents", assinafyConfig.getWorkspaceId());
            String apiUrl = buildApiUrl(endpoint);
            
            HttpHeaders headers = createHeaders(null);
            logRequest(apiUrl, HttpMethod.GET, headers, null);
            
            ResponseEntity<AssinafyDocumentListResponse> response = restTemplate.exchange(
                apiUrl, HttpMethod.GET,
                new HttpEntity<>(headers),
                AssinafyDocumentListResponse.class
            );
            
            ResponseValidator.validateResponse(response, "listar documentos do workspace");
            return response.getBody().getData();
        });
    }
       
    private String getOrCreateSigner(String name, String email) {
        String existingSignerId = findSignerByEmail(email, name);
        
        if (existingSignerId != null) {
            return existingSignerId;
        }
        
        return createSigner(name, email);
    }

    private String findSignerByEmail(String email, String name) {
        String endpoint = String.format("/accounts/%s/signers", assinafyConfig.getWorkspaceId());
        String apiUrl = buildApiUrl(endpoint);

        logRequest(apiUrl, HttpMethod.GET, createHeaders(null), null);
        
        ResponseEntity<AssinafySignersResponse> response = restTemplate.exchange(
            apiUrl, HttpMethod.GET,
            new HttpEntity<>(createHeaders(null)),
            AssinafySignersResponse.class);
        
        ResponseValidator.validateResponse(response, "buscar signatários");
        
        List<AssinafySignersResponse.SignerData> signers = response.getBody().getData();
        
        for (AssinafySignersResponse.SignerData signer : signers) {
            if (email.equalsIgnoreCase(signer.getEmail())) {
                
                if (name.equalsIgnoreCase(signer.getFull_name())) {
                    return signer.getId(); 
                } else {
                    throw new SignerConflictException(
                        email, 
                        signer.getFull_name(), 
                        name
                    );
                }
            }
        }
        
        return null; 
    }

    private String buildApiUrl(String endpoint) {
        return assinafyConfig.getUrl() + endpoint;
    }

    private <T> T executeWithErrorHandling(String operation, Supplier<T> action) {
        try {
            return action.get();
        } catch (Exception e) {
            logger.error("Falha na operação '{}': {}", operation, e.getMessage(), e);
            throw new AssinafyIntegrationException(
                ErrorCode.ASSINAFY_INTEGRATION_FAILED,
                "Erro ao " + operation + ": " + e.getMessage(),
                e
            );
        }
    }

}
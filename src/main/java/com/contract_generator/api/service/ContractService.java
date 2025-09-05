package com.contract_generator.api.service;

import com.contract_generator.api.dto.ContractDTO;
import com.contract_generator.api.exception.AssinafyIntegrationException;
import com.contract_generator.api.exception.ContractDuplicateException;
import com.contract_generator.api.exception.ContractNotFoundException;
import com.contract_generator.api.exception.ErrorCode;
import com.contract_generator.api.model.Contract;
import com.contract_generator.api.repository.ContractRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import java.util.Map;

@Service
public class ContractService {

    private static final Logger logger = LoggerFactory.getLogger(ContractService.class);
    
    private final ContractRepository repository;
    private final AssinafyService assinafyService;

    public ContractService(ContractRepository repository, AssinafyService assinafyService) {
        this.repository = repository;
        this.assinafyService = assinafyService;
    }

    @Transactional
    public Contract createContract(ContractDTO dto) {
        checkForDuplicateContracts(dto);
        Contract contract = new Contract(dto);
        Contract savedContract = repository.save(contract);
        
        try {
            String documentId = assinafyService.createDocumentInAssinafy(dto);
            savedContract.setAssinafyDocumentId(documentId);
            savedContract.setAssinafyStatus("pending_signature");
            savedContract.setLastStatusCheck(LocalDateTime.now());
            return repository.save(savedContract);
            
        } catch (Exception e) {
            logger.error("Falha na integração com Assinafy. Transação revertida: {}", e.getMessage());
            
            throw new AssinafyIntegrationException(
                ErrorCode.ASSINAFY_DOCUMENT_CREATION_FAILED,
                "Falha na integração com Assinafy: " + e.getMessage(),
                e
            );
        }
    }


    @Transactional
    public Contract syncContractStatus(Long contractId) {
        Contract contract = getContractById(contractId);
        
        if (contract.getAssinafyDocumentId() == null) {
            logger.warn("Contrato {} não possui ID do documento Assinafy", contractId);
          
            throw new AssinafyIntegrationException(
                ErrorCode.ASSINAFY_INTEGRATION_FAILED,
                "Contrato " + contractId + " não possui ID do documento Assinafy"
            );
        }
        
        try {
            Map<String, Object> documentStatus = assinafyService.getDocumentStatus(contract.getAssinafyDocumentId());
            String assinafyStatus = (String) documentStatus.get("status");
            
            contract.setAssinafyStatus(assinafyStatus);
            contract.setLastStatusCheck(LocalDateTime.now());
            
            return repository.save(contract);
            
        } catch (Exception e) {
            logger.error("Falha ao sincronizar status do contrato {}: {}", contractId, e.getMessage(), e);
            
            throw new AssinafyIntegrationException(
                ErrorCode.ASSINAFY_INTEGRATION_FAILED,
                "Falha ao sincronizar status do contrato " + contractId + ": " + e.getMessage(),
                e
            );
        }
    }

    @Transactional
    public List<Contract> syncAllContractsStatus() {
    List<Contract> contracts = repository.findByAssinafyDocumentIdIsNotNull();
    
    return contracts.parallelStream()
        .map(contract -> {
            try {
                return syncContractStatus(contract.getId());
            } catch (Exception e) {
                logger.warn("Falha ao sincronizar contrato {}: {}", contract.getId(), e.getMessage());
                return contract;
            }
        })
        .collect(Collectors.toList());
    }

    @Transactional
    public Contract updateContract(Long id, ContractDTO dto) {
        Contract existingContract = getContractById(id);
        
        if (!existingContract.getContractorCpfCnpj().equals(dto.contractorCpfCnpj()) ||
            !existingContract.getContractedCpfCnpj().equals(dto.contractedCpfCnpj()) ||
            !existingContract.getContractDescription().equals(dto.contractDescription())) {
            checkForDuplicateContracts(dto);
        }
        
        existingContract.setContractorFullName(dto.contractorFullName());
        existingContract.setContractorCpfCnpj(dto.contractorCpfCnpj());
        existingContract.setContractorEmail(dto.contractorEmail());
        existingContract.setContractedFullName(dto.contractedFullName());
        existingContract.setContractedCpfCnpj(dto.contractedCpfCnpj());
        existingContract.setContractedEmail(dto.contractedEmail());
        existingContract.setContractValue(dto.contractValue());
        existingContract.setStartDate(dto.startDate());
        existingContract.setTermMonths(dto.termMonths());
        existingContract.setCityState(dto.cityState());
        existingContract.setContractDescription(dto.contractDescription());
        
        return repository.save(existingContract);
    }

    @Transactional
    public void deleteContract(Long id) {
        Contract contract = getContractById(id);
        repository.delete(contract);
    }

    public Contract getContractById(Long id) {
    return repository.findById(id)
            .orElseThrow(() -> new ContractNotFoundException(
                "Contrato não encontrado com ID: " + id
            ));
    }

    public Page<Contract> getAllContracts(Pageable pageable) {
        return repository.findAll(pageable);
    }

    private void checkForDuplicateContracts(ContractDTO dto) {
        List<Contract> existingContracts = repository.findByContractorAndContracted(
            dto.contractorCpfCnpj(), dto.contractedCpfCnpj());
        
        for (Contract existing : existingContracts) {
            if (existing.getContractDescription().equalsIgnoreCase(dto.contractDescription()) &&
                existing.getStartDate().equals(dto.startDate())) {
               
                throw new ContractDuplicateException(
                    "Já existe um contrato similar entre " + 
                    dto.contractorFullName() + " e " + dto.contractedFullName()
                );
            }
        }
    }

}
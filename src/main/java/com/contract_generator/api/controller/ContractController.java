package com.contract_generator.api.controller;

import com.contract_generator.api.dto.ContractDTO;
import com.contract_generator.api.model.Contract;
import com.contract_generator.api.service.ContractService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/contracts")
public class ContractController {

    private final ContractService contractService;

    public ContractController(ContractService contractService) {
        this.contractService = contractService;
    }

    @PostMapping
    public ResponseEntity<?> createContract(@Valid @RequestBody ContractDTO contractDTO) {
        Contract createdContract = contractService.createContract(contractDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdContract); 
    }

    @GetMapping
    public ResponseEntity<Page<Contract>> getAllContracts(Pageable pageable) {
        Page<Contract> contracts = contractService.getAllContracts(pageable);
        return ResponseEntity.ok(contracts);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Contract> getContractById(@PathVariable Long id) {
        Contract contract = contractService.getContractById(id);
        return ResponseEntity.ok(contract);
    }

    @PostMapping("/sync-all-status")
    public ResponseEntity<?> syncAllContractsStatus() {
        List<Contract> contracts = contractService.syncAllContractsStatus();
        
        return ResponseEntity.ok(Map.of(
            "message", "Sincronização concluída",
            "contractsUpdated", contracts.size()
        ));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateContract(@PathVariable Long id, @Valid @RequestBody ContractDTO contractDTO) {
        Contract updatedContract = contractService.updateContract(id, contractDTO);
        return ResponseEntity.ok(updatedContract);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteContract(@PathVariable Long id) {
        contractService.deleteContract(id);
        return ResponseEntity.noContent().build();
    }

}
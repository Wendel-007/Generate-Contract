package com.contract_generator.api.repository;

import com.contract_generator.api.model.Contract;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ContractRepository extends JpaRepository<Contract, Long> {

    @Query("SELECT c FROM Contract c WHERE c.contractorCpfCnpj = :contractorCpfCnpj AND c.contractedCpfCnpj = :contractedCpfCnpj")
    List<Contract> findByContractorAndContracted(
        @Param("contractorCpfCnpj") String contractorCpfCnpj,
        @Param("contractedCpfCnpj") String contractedCpfCnpj);
    
    Page<Contract> findAll(Pageable pageable);

    List<Contract> findByAssinafyDocumentIdIsNotNull();
}
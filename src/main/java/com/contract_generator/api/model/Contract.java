package com.contract_generator.api.model;

import com.contract_generator.api.dto.ContractDTO;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "contracts")
public class Contract {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "contractor_full_name", nullable = false)
    private String contractorFullName;
    
    @Column(name = "contractor_cpf_cnpj", nullable = false)
    private String contractorCpfCnpj;
    
    @Column(name = "contractor_email", nullable = false)
    private String contractorEmail;
    
    @Column(name = "contracted_full_name", nullable = false)
    private String contractedFullName;
    
    @Column(name = "contracted_cpf_cnpj", nullable = false)
    private String contractedCpfCnpj;
    
    @Column(name = "contracted_email", nullable = false)
    private String contractedEmail;
    
    @Column(name = "contract_value", nullable = false)
    private BigDecimal contractValue;
    
    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;
    
    @Column(name = "term_months", nullable = false)
    private Integer termMonths;
    
    @Column(name = "city_state", nullable = false)
    private String cityState;
    
    @Column(name = "contract_description", nullable = false, columnDefinition = "TEXT")
    private String contractDescription;

    @Column(name = "assinafy_document_id")
    private String assinafyDocumentId;

    @Column(name = "assinafy_status")
    private String assinafyStatus;

    @Column(name = "last_status_check")
    private LocalDateTime lastStatusCheck;
    
    @Column(name = "created_at")
    private LocalDate createdAt = LocalDate.now();
    
    public Contract() {}
    
    public Contract(ContractDTO dto) {
        this.contractorFullName = dto.contractorFullName();
        this.contractorCpfCnpj = dto.contractorCpfCnpj();
        this.contractorEmail = dto.contractorEmail();
        this.contractedFullName = dto.contractedFullName();
        this.contractedCpfCnpj = dto.contractedCpfCnpj();
        this.contractedEmail = dto.contractedEmail();
        this.contractValue = dto.contractValue();
        this.startDate = dto.startDate();
        this.termMonths = dto.termMonths();
        this.cityState = dto.cityState();
        this.contractDescription = dto.contractDescription();
        this.assinafyDocumentId = null;
        this.assinafyStatus = null;
        this.lastStatusCheck = null;
    }
   
 
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getAssinafyDocumentId() { return assinafyDocumentId; }
    public void setAssinafyDocumentId(String assinafyDocumentId) { this.assinafyDocumentId = assinafyDocumentId; }
    
    public String getAssinafyStatus() { return assinafyStatus;  }
    public void setAssinafyStatus(String assinafyStatus) { this.assinafyStatus = assinafyStatus; }
    
    public LocalDateTime getLastStatusCheck() { return lastStatusCheck; }
    public void setLastStatusCheck(LocalDateTime lastStatusCheck) {this.lastStatusCheck = lastStatusCheck; }

    public String getContractorFullName() { return contractorFullName; }
    public void setContractorFullName(String contractorFullName) { this.contractorFullName = contractorFullName; }
    
    public String getContractorCpfCnpj() { return contractorCpfCnpj; }
    public void setContractorCpfCnpj(String contractorCpfCnpj) { this.contractorCpfCnpj = contractorCpfCnpj; }
    
    public String getContractorEmail() { return contractorEmail; }
    public void setContractorEmail(String contractorEmail) { this.contractorEmail = contractorEmail; }
    
    public String getContractedFullName() { return contractedFullName; }
    public void setContractedFullName(String contractedFullName) { this.contractedFullName = contractedFullName; }
    
    public String getContractedCpfCnpj() { return contractedCpfCnpj; }
    public void setContractedCpfCnpj(String contractedCpfCnpj) { this.contractedCpfCnpj = contractedCpfCnpj; }
    
    public String getContractedEmail() { return contractedEmail; }
    public void setContractedEmail(String contractedEmail) { this.contractedEmail = contractedEmail; }
    
    public BigDecimal getContractValue() { return contractValue; }
    public void setContractValue(BigDecimal contractValue) { this.contractValue = contractValue; }
    
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    
    public Integer getTermMonths() { return termMonths; }
    public void setTermMonths(Integer termMonths) { this.termMonths = termMonths; }
    
    public String getCityState() { return cityState; }
    public void setCityState(String cityState) { this.cityState = cityState; }
    
    public String getContractDescription() { return contractDescription; }
    public void setContractDescription(String contractDescription) { this.contractDescription = contractDescription; }

    public LocalDate getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDate createdAt) { this.createdAt = createdAt; }
}
package com.contract_generator.api.dto;

import com.contract_generator.api.validation.CpfCnpj;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.FutureOrPresent;
import java.math.BigDecimal;
import java.time.LocalDate;

public record ContractDTO(
        // Dados do contratante
        @NotBlank(message = "Nome completo do contratante é obrigatório")
        String contractorFullName,
        
        @NotBlank(message = "CPF/CNPJ do contratante é obrigatório")
        @CpfCnpj(message = "CPF/CNPJ do contratante inválido")
        String contractorCpfCnpj,
        
        @NotBlank(message = "E-mail do contratante é obrigatório")
        @Email(message = "E-mail do contratante deve ser válido")
        String contractorEmail,

        // Dados do contratado
        @NotBlank(message = "Nome completo do contratado é obrigatório")
        String contractedFullName,
        
        @NotBlank(message = "CPF/CNPJ do contratado é obrigatório")
        @CpfCnpj(message = "CPF/CNPJ do contratado inválido")
        String contractedCpfCnpj,
        
        @NotBlank(message = "E-mail do contratado é obrigatório")
        @Email(message = "E-mail do contratado deve ser válido")
        String contractedEmail,

        // Dados do contrato
        @NotNull(message = "Valor do contrato é obrigatório")
        @Positive(message = "Valor do contrato deve ser positivo")
        BigDecimal contractValue,
        
        @NotNull(message = "Data de início é obrigatória")
        @FutureOrPresent(message = "Data de início não pode ser retroativa")
        LocalDate startDate,
        
        @NotNull(message = "Prazo em meses é obrigatório")
        @Positive(message = "Prazo deve ser positivo")
        Integer termMonths,
        
        @NotBlank(message = "Cidade/UF é obrigatória")
        String cityState,
        
        @NotBlank(message = "Objeto/descrição do contrato é obrigatório")
        String contractDescription
) {}
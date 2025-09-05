package com.contract_generator.api.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.regex.Pattern;

public class CpfCnpjValidator implements ConstraintValidator<CpfCnpj, String> {

    private static final Pattern CPF_PATTERN = Pattern.compile("^\\d{11}$");
    private static final Pattern CNPJ_PATTERN = Pattern.compile("^\\d{14}$");

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.trim().isEmpty()) {
            return false;
        }

        String cleaned = value.replaceAll("[^0-9]", "");

        if (cleaned.length() == 11) {
            return CPF_PATTERN.matcher(cleaned).matches() && isValidCPF(cleaned);
        } else if (cleaned.length() == 14) {
            return CNPJ_PATTERN.matcher(cleaned).matches() && isValidCNPJ(cleaned);
        }

        return false;
    }

    private boolean isValidCPF(String cpf) {
        return !cpf.matches("(\\d)\\1{10}"); // Rejeita CPFs com todos dígitos iguais
    }

    private boolean isValidCNPJ(String cnpj) {
        return !cnpj.matches("(\\d)\\1{13}"); // Rejeita CNPJs com todos dígitos iguais
    }
}


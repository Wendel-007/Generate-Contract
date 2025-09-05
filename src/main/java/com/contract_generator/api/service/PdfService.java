package com.contract_generator.api.service;

import com.contract_generator.api.dto.ContractDTO;
import com.contract_generator.api.util.PdfGenerator;
import org.springframework.stereotype.Service;

@Service
public class PdfService {

    private final PdfGenerator pdfGenerator;

    public PdfService(PdfGenerator pdfGenerator) {
        this.pdfGenerator = pdfGenerator;
    }

    public byte[] generateContractPdf(ContractDTO contractDTO) {
        return pdfGenerator.generateContractPdf(contractDTO);
    }

}
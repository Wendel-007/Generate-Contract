package com.contract_generator.api.util;

import com.contract_generator.api.dto.ContractDTO;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Component
public class PdfGenerator {

    public byte[] generateContractPdf(ContractDTO contractDTO) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try {
            Document document = new Document();
            PdfWriter.getInstance(document, baos);
            
            document.open();
            
            // Título
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
            Paragraph title = new Paragraph("CONTRATO DE PRESTAÇÃO DE SERVIÇOS", titleFont);
            title.setAlignment(Paragraph.ALIGN_CENTER);
            title.setSpacingAfter(20);
            document.add(title);
            
            // Introdução
            Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
            Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 12);
            
            // Dados do Contratante
            Paragraph contractorIntro = new Paragraph();
            contractorIntro.add(new Chunk("CONTRATANTE: ", boldFont));
            contractorIntro.add(new Chunk(contractDTO.contractorFullName() + ", ", normalFont));
            contractorIntro.add(new Chunk("pessoa jurídica de direito privado, inscrita no CNPJ/MF sob o nº ", normalFont));
            contractorIntro.add(new Chunk(formatCpfCnpj(contractDTO.contractorCpfCnpj()) + ".", normalFont));
            contractorIntro.setSpacingAfter(15);
            document.add(contractorIntro);
            
            // Dados do Contratado
            Paragraph contractedIntro = new Paragraph();
            contractedIntro.add(new Chunk("CONTRATADO: ", boldFont));
            contractedIntro.add(new Chunk(contractDTO.contractedFullName() + ", ", normalFont));
            contractedIntro.add(new Chunk("pessoa física, inscrita no CPF sob o nº ", normalFont));
            contractedIntro.add(new Chunk(formatCpfCnpj(contractDTO.contractedCpfCnpj()) + ".", normalFont));
            contractedIntro.setSpacingAfter(20);
            document.add(contractedIntro);
            
            // Cláusula 1 - Do Objeto do Contrato
            Paragraph clause1Title = new Paragraph("1. DO OBJETO DO CONTRATO:", boldFont);
            clause1Title.setSpacingAfter(10);
            document.add(clause1Title);
            
            Paragraph clause1Content = new Paragraph();
            clause1Content.add(new Chunk("O presente contrato tem como objeto a prestação de serviços de ", normalFont));
            clause1Content.add(new Chunk(contractDTO.contractDescription(), normalFont));
            clause1Content.add(new Chunk(", pela pessoa contratada à empresa contratante.", normalFont));
            clause1Content.setSpacingAfter(20);
            document.add(clause1Content);
            
            // Cláusula 2 - Do Prazo de Vigência
            Paragraph clause2Title = new Paragraph("2. DO PRAZO DE VIGÊNCIA", boldFont);
            clause2Title.setSpacingAfter(10);
            document.add(clause2Title);
            
            Paragraph clause21 = new Paragraph();
            clause21.add(new Chunk("2.1 Este contrato terá vigência de ", normalFont));
            clause21.add(new Chunk(contractDTO.termMonths() + " meses", normalFont));
            clause21.add(new Chunk(", contados a partir da data de sua assinatura, sendo automaticamente encerrado ao término desse período, salvo se prorrogado conforme disposto nesta cláusula.", normalFont));
            clause21.setSpacingAfter(10);
            document.add(clause21);
            
            Paragraph clause23 = new Paragraph("2.3 A formalização do acordo para prorrogação deverá ser realizada por meio de um aditivo contratual, que deverá ser assinado por representantes legais de ambas as partes, contendo todas as condições devidamente ajustadas para a continuidade da prestação de serviços.", normalFont);
            clause23.setSpacingAfter(20);
            document.add(clause23);
            
            // Cláusula 3 - Do Pagamento
            Paragraph clause3Title = new Paragraph("3. DO PAGAMENTO", boldFont);
            clause3Title.setSpacingAfter(10);
            document.add(clause3Title);
            
            Paragraph clause31 = new Paragraph();
            clause31.add(new Chunk("3.1 O pagamento pelos serviços prestados pela Contratada será realizado pela Contratante com a periodicidade de 1 mês, no valor de ", normalFont));
            clause31.add(new Chunk(formatCurrency(contractDTO.contractValue()), normalFont));
            clause31.add(new Chunk(", conforme estipulado neste contrato.", normalFont));
            clause31.setSpacingAfter(20);
            document.add(clause31);
            
            // Data e local
            Paragraph dateLocation = new Paragraph();
            dateLocation.add(new Chunk("Local e data: ", normalFont));
            dateLocation.add(new Chunk(contractDTO.cityState() + ", ", normalFont));
            dateLocation.add(new Chunk(formatDate(LocalDate.now()) + ".", normalFont));
            dateLocation.setSpacingAfter(30);
            document.add(dateLocation);
            
            
            document.close();
            return baos.toByteArray();
            
        } catch (DocumentException e) {
            throw new RuntimeException("Erro ao gerar PDF do contrato", e);
        }
    }

    private String formatCpfCnpj(String cpfCnpj) {
        String cleaned = cpfCnpj.replaceAll("[^0-9]", "");
        if (cleaned.length() == 11) {
            return cleaned.replaceAll("(\\d{3})(\\d{3})(\\d{3})(\\d{2})", "$1.$2.$3-$4");
        } else if (cleaned.length() == 14) {
            return cleaned.replaceAll("(\\d{2})(\\d{3})(\\d{3})(\\d{4})(\\d{2})", "$1.$2.$3/$4-$5");
        }
        return cpfCnpj;
    }

    private String formatCurrency(BigDecimal value) {
        return NumberFormat.getCurrencyInstance(new Locale("pt", "BR")).format(value);
    }

    private String formatDate(LocalDate date) {
        return date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }
}
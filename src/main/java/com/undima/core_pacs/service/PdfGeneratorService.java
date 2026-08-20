package com.undima.core_pacs.service;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.undima.core_pacs.entity.Patient;
import com.undima.core_pacs.entity.Report;
import com.undima.core_pacs.entity.Study;
import com.undima.core_pacs.entity.User;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.awt.Color;
import java.time.format.DateTimeFormatter;

@Service
public class PdfGeneratorService {
    private static final Font FONT_TITLE = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 15, new Color(0, 51, 102));
    private static final Font FONT_SUBTITLE = FontFactory.getFont(FontFactory.HELVETICA, 9, Color.DARK_GRAY);
    private static final Font FONT_HEADER = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.BLACK);
    private static final Font FONT_BODY = FontFactory.getFont(FontFactory.HELVETICA, 9.5f, Color.BLACK);
    private static final Font FONT_SECTION = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, new Color(0, 51, 102));
    private static final Font FONT_FOOTER = FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 8.5f, Color.GRAY);
    private static final Font FONT_CRITICAL = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, new Color(180, 0, 0));

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");



    public byte[] generateReportPdf(Report report) {

        Document document = new Document(PageSize.A4, 36, 36, 36, 36);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try {
            PdfWriter.getInstance(document, out);
            document.open();
            Study study = report.getStudy();
            //Cabeçalho Institucional
            addHeader(document, study);
            //Alerta de Achado Crítico (se aplicável)
            if (Boolean.TRUE.equals(report.getIsCriticalFinding())) {
                addCriticalFindingBanner(document, report);
            }
            //Tabela Estruturada de Metadados (Paciente e Exame)
            addPatientAndStudyMetadata(document, report, study);
            // Divisor
            document.add(new Paragraph("\n"));

            //Seções Estruturadas do Laudo Médico
            if (isNotBlank(report.getClinicalHistory())) {
                addReportSection(document, "HISTÓRIA CLÍNICA", report.getClinicalHistory());
            }

            if (isNotBlank(report.getTechnique())) {
                addReportSection(document, "TÉCNICA", report.getTechnique());
            }

            if (isNotBlank(report.getComparisonPriors())) {
                addReportSection(document, "ESTUDOS ANTERIORES / COMPARAÇÃO", report.getComparisonPriors());
            }

            if (isNotBlank(report.getFindings())) {
                addReportSection(document, "RELATÓRIO / ACHADOS", report.getFindings());
            }

            if (isNotBlank(report.getConclusion())) {
                addReportSection(document, "IMPRESSÃO DIAGNÓSTICA / CONCLUSÃO", report.getConclusion());
            }

            if (isNotBlank(report.getRecommendations())) {
                addReportSection(document, "RECOMENDAÇÕES", report.getRecommendations());
            }

            //Adendo / Nota de Retificação (Se laudo alterado)
            if (isNotBlank(report.getAddendumText())) {
                addAddendumSection(document, report);
            }

            //Bloco de Assinatura Médica
            addSignatureBlock(document, report.getRadiologist(), report);

            document.close();
        } catch (DocumentException e) {
            throw new RuntimeException("Erro ao gerar PDF do laudo médico", e);
        }
        return out.toByteArray();
    }

    private void addHeader(Document document, Study study) throws DocumentException {
        String instName = (study != null && study.getInstitutionName() != null)
                ? study.getInstitutionName().toUpperCase()
                : "HOSPITAL CENTRAL DO LUBANGO";

        Paragraph title = new Paragraph(instName, FONT_TITLE);
        title.setAlignment(Element.ALIGN_CENTER);
        document.add(title);
        Paragraph subtitle = new Paragraph("SERVIÇO DE RADIOLOGIA E IMAGENOLOGIA - LAUDO MÉDICO", FONT_SUBTITLE);
        subtitle.setAlignment(Element.ALIGN_CENTER);
        subtitle.setSpacingAfter(15);
        document.add(subtitle);
    }

    private void addCriticalFindingBanner(Document document, Report report) throws DocumentException {
        PdfPTable table = new PdfPTable(1);
        table.setWidthPercentage(100);
        table.setSpacingAfter(10f);

        PdfPCell cell = new PdfPCell();
        cell.setBackgroundColor(new Color(255, 235, 235));
        cell.setBorderColor(new Color(200, 0, 0));
        cell.setPadding(8);

        Paragraph p = new Paragraph("COMUNICADO DE ACHADO CRÍTICO COMUNICADO AO MÉDICO ASSISTENTE", FONT_CRITICAL);
        p.setAlignment(Element.ALIGN_CENTER);
        cell.addElement(p);

        if (isNotBlank(report.getCriticalFindingRecipient())) {
            Paragraph detail = new Paragraph(
                    String.format("Notificado a: %s | Via: %s",
                            report.getCriticalFindingRecipient(),
                            report.getCriticalFindingMethod() != null ? report.getCriticalFindingMethod() : "Direta"),
                    FONT_FOOTER
            );
            detail.setAlignment(Element.ALIGN_CENTER);
            cell.addElement(detail);
        }
        table.addCell(cell);
        document.add(table);
    }

    private void addPatientAndStudyMetadata(Document document, Report report, Study study) throws DocumentException {
        Patient patient = study != null ? study.getPatient() : null;

        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        table.setSpacingBefore(5f);
        table.setSpacingAfter(10f);

        // Resolução defensiva do nome do paciente
        String patientName = (report.getPatientName() != null) ? report.getPatientName()
                : (study != null && study.getPatientName() != null ? study.getPatientName()
                : (patient != null ? patient.getFullName() : "N/A"));

        // Resolução defensiva do ID do paciente
        String patientId = (report.getPatientId() != null) ? report.getPatientId()
                : (study != null && study.getPatientIdDicom() != null ? study.getPatientIdDicom()
                : (patient != null ? patient.getPatientId() : "N/A"));

        // Modalidade
        String modality = (study != null && study.getModalities() != null) ? study.getModalities()
                : (study != null ? study.getMainModality() : "N/A");

        // Data do estudo
        String studyDateStr = (study != null && study.getStudyDate() != null)
                ? study.getStudyDate().format(DATE_FORMATTER)
                : "N/A";

        addTableCell(table, "Paciente:", patientName, FONT_HEADER, FONT_BODY);
        addTableCell(table, "ID Paciente:", patientId, FONT_HEADER, FONT_BODY);

        addTableCell(table, "Nº Processo:", defaultIfNull(report.getProcessNumber(), "N/A"), FONT_HEADER, FONT_BODY);
        addTableCell(table, "Modalidade:", modality, FONT_HEADER, FONT_BODY);

        addTableCell(table, "Accession Number:", study != null ? study.getAccessionNumber() : "N/A", FONT_HEADER, FONT_BODY);
        addTableCell(table, "Data do Exame:", studyDateStr, FONT_HEADER, FONT_BODY);

        addTableCell(table, "Médico Solicitante:", defaultIfNull(report.getReferringPhysician(),
                study != null ? study.getReferringPhysician() : "N/A"), FONT_HEADER, FONT_BODY);
        addTableCell(table, "Serviço / Dep.:", defaultIfNull(report.getDepartment(), "N/A"), FONT_HEADER, FONT_BODY);

        if (study != null && isNotBlank(study.getDescription())) {
            PdfPCell descCell = new PdfPCell();
            descCell.setColspan(2);
            descCell.setBackgroundColor(new Color(245, 247, 250));
            descCell.setPadding(5);
            descCell.setBorderColor(new Color(220, 220, 220));

            Phrase phrase = new Phrase();
            phrase.add(new Chunk("Exame Realizado: ", FONT_HEADER));
            phrase.add(new Chunk(study.getDescription(), FONT_BODY));
            descCell.addElement(phrase);
            table.addCell(descCell);
        }
        document.add(table);
    }

    private void addTableCell(PdfPTable table, String label, String value, Font labelFont, Font valueFont) {
        PdfPCell cell = new PdfPCell();
        cell.setBorderColor(new Color(220, 220, 220));
        cell.setPadding(5);
        cell.setBackgroundColor(new Color(248, 249, 250));

        Phrase phrase = new Phrase();
        phrase.add(new Chunk(label + " ", labelFont));
        phrase.add(new Chunk(value != null ? value : "-", valueFont));

        cell.addElement(phrase);
        table.addCell(cell);
    }

    private void addReportSection(Document document, String title, String content) throws DocumentException {
        Paragraph sectionTitle = new Paragraph(title, FONT_SECTION);
        sectionTitle.setSpacingBefore(8);
        sectionTitle.setSpacingAfter(3);
        document.add(sectionTitle);

        Paragraph body = new Paragraph(content, FONT_BODY);
        body.setSpacingAfter(10);
        body.setLeading(13f); // Espaçamento entre linhas
        document.add(body);
    }

    private void addAddendumSection(Document document, Report report) throws DocumentException {
        Paragraph sectionTitle = new Paragraph("ADENDO / RETIFICAÇÃO", FONT_SECTION);
        sectionTitle.setSpacingBefore(10);
        sectionTitle.setSpacingAfter(3);
        document.add(sectionTitle);

        String headerText = "";
        if (report.getUpdatedAt() != null) {
            headerText = String.format("Retificado em: %s\n", report.getUpdatedAt().format(DATE_TIME_FORMATTER));
        }

        Paragraph body = new Paragraph(headerText + report.getAddendumText(), FONT_BODY);
        body.setSpacingAfter(10);
        body.setLeading(13f);
        document.add(body);
    }

    private void addSignatureBlock(Document document, User radiologist, Report report) throws DocumentException {
        Paragraph space = new Paragraph("\n");
        document.add(space);

        PdfPTable table = new PdfPTable(1);
        table.setWidthPercentage(60);
        table.setHorizontalAlignment(Element.ALIGN_CENTER);

        PdfPCell cell = new PdfPCell();
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);

        Paragraph line = new Paragraph("__________________________________________________", FONT_BODY);
        line.setAlignment(Element.ALIGN_CENTER);
        cell.addElement(line);

        String doctorName = radiologist != null ? "Dr(a). " + radiologist.getFullName() : "Dr(a). Radiologista";
        Paragraph doctorNamePara = new Paragraph(doctorName, FONT_HEADER);
        doctorNamePara.setAlignment(Element.ALIGN_CENTER);
        cell.addElement(doctorNamePara);

        Paragraph docInfo = new Paragraph("Médico(a) Radiologista", FONT_FOOTER);
        docInfo.setAlignment(Element.ALIGN_CENTER);
        cell.addElement(docInfo);

        if (report.getUpdatedAt() != null) {
            Paragraph finalizedDate = new Paragraph(
                    "Laudo assinado digitalmente em: " + report.getUpdatedAt().format(DATE_TIME_FORMATTER),
                    FONT_FOOTER
            );
            finalizedDate.setAlignment(Element.ALIGN_CENTER);
            cell.addElement(finalizedDate);
        }

        table.addCell(cell);
        document.add(table);
    }

    private boolean isNotBlank(String str) {
        return str != null && !str.isBlank();
    }

    private String defaultIfNull(String val, String defaultVal) {
        return isNotBlank(val) ? val : defaultVal;
    }
}
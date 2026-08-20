package com.undima.core_pacs.service;

import com.lowagie.text.*;
import com.lowagie.text.Font;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.undima.core_pacs.dto.ClinicalDashboardResponseDto;
import com.undima.core_pacs.dto.ClinicalDashboardResponseDto.ModalityStatisticDto;
import com.undima.core_pacs.repository.InstitutionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.awt.*;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Slf4j
@Service
@RequiredArgsConstructor
public class DashboardExportService {
    private static final DateTimeFormatter DISPLAY_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private final InstitutionRepository institutionRepository;
    /**
     * Gera relatório estruturado em CSV.
     */
    public byte[] generateCsvReport(ClinicalDashboardResponseDto stats) {
        String institutionName = institutionRepository.findById(1L).get().getName();
        StringBuilder csv = new StringBuilder();

        // UTF-8 BOM para garantir acentuação correta no Excel
        csv.append('\uFEFF');

        // Cabeçalho
        csv.append(institutionName + "\n");
        csv.append("Periodo:,").append(stats.getPeriod().getStartDate()).append(" ate ").append(stats.getPeriod().getEndDate()).append("\n");
        csv.append("Data de Geracao:,").append(LocalDateTime.now().format(DISPLAY_FORMATTER)).append("\n\n");

        // Resumo de Estados
        csv.append("RESUMO DE ESTADOS\n");
        csv.append("Estado,Quantidade\n");
        csv.append("EXAMES PENDENTES(AGUARDAM LAUDO),").append(stats.getSummary().getPendingExam()).append("\n");
        csv.append("EXAMES FINALIZADOS,").append(stats.getSummary().getFinalizedExam()).append("\n");
        csv.append("LAUDO EM RASCUNHO,").append(stats.getSummary().getDraftReport()).append("\n");
        csv.append("LAUDO FINALIZADOS,").append(stats.getSummary().getFinalizedReport()).append("\n");
        csv.append("TOTAL DE EXAMES,").append(stats.getSummary().getTotalExams()).append("\n\n");

        // Exames por Modalidade
        csv.append("EXAMES POR MODALIDADE\n");
        csv.append("Modalidade,Quantidade\n");
        if (stats.getModalities() != null) {
            for (ModalityStatisticDto m : stats.getModalities()) {
                csv.append(m.getModality()).append(",").append(m.getCount()).append("\n");
            }
        }
        return csv.toString().getBytes(StandardCharsets.UTF_8);
    }

    /**
     * Gera relatório estatístico em PDF formatado via iText.
     */
    public byte[] generatePdfReport(ClinicalDashboardResponseDto stats) {
        Document document = new Document(PageSize.A4, 36, 36, 36, 36); // Margens de 36pt (~0.5 polegada)

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            PdfWriter.getInstance(document, out);
            document.open();

            // Definindo Fontes
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, Color.BLUE);
            Font subtitleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, Color.DARK_GRAY);
            Font sectionFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, Color.BLACK);
            Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.BLACK);
            Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.BLACK);
            Font metaFont = FontFactory.getFont(FontFactory.HELVETICA, 9, Color.GRAY);

            // Título Institucional
            String institutionName = institutionRepository.findById(1L).get().getName();
            Paragraph title = new Paragraph(institutionName, titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);

            Paragraph subtitle = new Paragraph("Relatório Clínico Estatístico", subtitleFont);
            subtitle.setAlignment(Element.ALIGN_CENTER);
            subtitle.setSpacingAfter(15);
            document.add(subtitle);

            // Metadados do Relatório
            String metaText = String.format("Período Analisado: %s a %s | Gerado em: %s",
                    stats.getPeriod().getStartDate(),
                    stats.getPeriod().getEndDate(),
                    LocalDateTime.now().format(DISPLAY_FORMATTER));

            Paragraph meta = new Paragraph(metaText, metaFont);
            meta.setSpacingAfter(20);
            document.add(meta);

            // -----------------------------------------------------------------
            // Tabela 1: Resumo dos Estados
            // -----------------------------------------------------------------
            Paragraph sec1 = new Paragraph("Resumo Operacional", sectionFont);
            sec1.setSpacingAfter(8);
            document.add(sec1);

            PdfPTable summaryTable = new PdfPTable(2);
            summaryTable.setWidthPercentage(100);
            summaryTable.setWidths(new float[]{70, 30});

            // Cabeçalho da Tabela 1
            addHeaderCell(summaryTable, "Indicador / Status", boldFont);
            addHeaderCell(summaryTable, "Quantidade", boldFont);

            // Dados
            addBodyCell(summaryTable, "Exames Pendentes", normalFont);
            addBodyCell(summaryTable, String.valueOf(stats.getSummary().getPendingExam()), normalFont);

            addBodyCell(summaryTable, "Exames Finalizados", normalFont);
            addBodyCell(summaryTable, String.valueOf(stats.getSummary().getFinalizedExam()), normalFont);

            addBodyCell(summaryTable, "Laudos em Rascunho", normalFont);
            addBodyCell(summaryTable, String.valueOf(stats.getSummary().getDraftReport()), normalFont);

            addBodyCell(summaryTable, "Laudos Finalizados", normalFont);
            addBodyCell(summaryTable, String.valueOf(stats.getSummary().getFinalizedReport()), normalFont);

            // Totalizador
            addHeaderCell(summaryTable, "Total de Exames Processados", boldFont);
            addHeaderCell(summaryTable, String.valueOf(stats.getSummary().getTotalExams()), boldFont);

            document.add(summaryTable);

            // Espaçamento entre tabelas
            Paragraph space = new Paragraph(" ");
            space.setSpacingAfter(10);
            document.add(space);

            // -----------------------------------------------------------------
            // Tabela 2: Distribuição por Modalidade
            // -----------------------------------------------------------------
            Paragraph sec2 = new Paragraph("Distribuição por Modalidade", sectionFont);
            sec2.setSpacingAfter(8);
            document.add(sec2);

            PdfPTable modalityTable = new PdfPTable(2);
            modalityTable.setWidthPercentage(100);
            modalityTable.setWidths(new float[]{70, 30});

            // Cabeçalho da Tabela 2
            addHeaderCell(modalityTable, "Modalidade", boldFont);
            addHeaderCell(modalityTable, "Exames Realizados", boldFont);

            if (stats.getModalities() != null && !stats.getModalities().isEmpty()) {
                for (ModalityStatisticDto mod : stats.getModalities()) {
                    addBodyCell(modalityTable, mod.getModality(), normalFont);
                    addBodyCell(modalityTable, String.valueOf(mod.getCount()), normalFont);
                }
            } else {
                PdfPCell emptyCell = new PdfPCell(new Phrase("Nenhum dado registrado para o período.", normalFont));
                emptyCell.setColspan(2);
                emptyCell.setPadding(6);
                modalityTable.addCell(emptyCell);
            }
            document.add(modalityTable);
            document.close();
            return out.toByteArray();
        } catch (Exception e) {
            log.error("Erro ao gerar PDF do dashboard clínico usando com.lowagie.text", e);
            throw new RuntimeException("Falha na geração do relatório PDF", e);
        }
    }

    // Métodos auxiliares para estilizar células da tabela OpenPDF
    private void addHeaderCell(PdfPTable table, String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBackgroundColor(Color.LIGHT_GRAY);
        cell.setPadding(6);
        table.addCell(cell);
    }

    private void addBodyCell(PdfPTable table, String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setPadding(6);
        table.addCell(cell);
    }
}

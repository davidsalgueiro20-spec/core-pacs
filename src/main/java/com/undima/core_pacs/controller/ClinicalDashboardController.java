package com.undima.core_pacs.controller;

import com.undima.core_pacs.annotation.Auditable;
import com.undima.core_pacs.dto.AdminDashboardSummaryDto;
import com.undima.core_pacs.dto.ClinicalDashboardResponseDto;
import com.undima.core_pacs.service.DashboardService;
import com.undima.core_pacs.service.DashboardExportService;
import com.undima.core_pacs.util.ConstEndpoint;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping(ConstEndpoint.ENDPOINT_BASE_V1 + "dashboard/clinical")
@RequiredArgsConstructor
public class ClinicalDashboardController {

    private final DashboardService dashboardService;
    private final DashboardExportService dashboardExportService;

    /**
     * Obtém as estatísticas consolidadas do dashboard clínico.
     */
    @GetMapping("/statistics")
    @PreAuthorize("hasAnyRole('MEDICO', 'ADMINISTRATOR', 'ADMIN', 'DIRETOR_CLINICO')")
    @Auditable(action = "VIEW_CLINICAL_DASHBOARD_STATISTICS")
    public ResponseEntity<ClinicalDashboardResponseDto> getStatistics(
            @RequestParam(value = "startDate", required = false) String startDate,
            @RequestParam(value = "endDate", required = false) String endDate) {

        ClinicalDashboardResponseDto stats = dashboardService.getDashboardStatistics(startDate, endDate);
        return ResponseEntity.ok(stats);
    }

    /**
     * Exporta o relatório analítico em formato CSV.
     */
    @GetMapping("/report/csv")
    @PreAuthorize("hasAnyRole('MEDICO', 'ADMINISTRATOR', 'ADMIN', 'DIRETOR_CLINICO')")
    @Auditable(action = "EXPORT_DASHBOARD_CSV")
    public ResponseEntity<byte[]> exportCsv(
            @RequestParam(value = "startDate", required = false) String startDate,
            @RequestParam(value = "endDate", required = false) String endDate) {

        ClinicalDashboardResponseDto stats = dashboardService.getDashboardStatistics(startDate, endDate);
        byte[] csvBytes = dashboardExportService.generateCsvReport(stats);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(new MediaType("text", "csv", StandardCharsets.UTF_8));
        headers.setContentDisposition(ContentDisposition.attachment().filename("relatorio_clinico.csv").build());
        return new ResponseEntity<>(csvBytes, headers, HttpStatus.OK);
    }

    /**
     * Exporta o relatório em formato PDF.
     */
    @GetMapping("/report/pdf")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_RADIOLOGIST', 'ROLE_DOCTOR', 'ROLE_TECHNICIAN', 'ROLE_CLINICAL_DIRECTOR')")
    @Auditable(action = "EXPORT_DASHBOARD_PDF")
    public ResponseEntity<byte[]> exportPdf(
            @RequestParam(value = "startDate", required = false) String startDate,
            @RequestParam(value = "endDate", required = false) String endDate) {

        ClinicalDashboardResponseDto stats = dashboardService.getDashboardStatistics(startDate, endDate);
        byte[] pdfBytes = dashboardExportService.generatePdfReport(stats);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.attachment().filename("relatorio_clinico_estatistico.pdf").build());
        return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);
    }

    @GetMapping("/admin/summary")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN')")
    @Auditable(action = "VIEW_ADMIN_DASHBOARD")
    public ResponseEntity<AdminDashboardSummaryDto> getSummary() {
        AdminDashboardSummaryDto summary = dashboardService.getAdminDashboardSummary();
        return ResponseEntity.ok(summary);
    }
}

package com.undima.core_pacs.controller;

import com.undima.core_pacs.util.ConstEndpoint;

import com.undima.core_pacs.annotation.Auditable;
import com.undima.core_pacs.dto.PageResponse;
import com.undima.core_pacs.dto.request.ReportRequestDTO;
import com.undima.core_pacs.dto.response.ReportResponseDTO;
import com.undima.core_pacs.service.ReportService;
import com.undima.core_pacs.util.Enum.EReportStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@RequestMapping(ConstEndpoint.ENDPOINT_BASE_V1 + "reports")
@RequiredArgsConstructor
@Tag(name = "Reports", description = "Gestão e emissão de laudos médicos do PACS")
@SecurityRequirement(name = "bearerAuth")
public class ReportController {
    private final ReportService reportService;

    @GetMapping
    @Auditable(action = "LIST_REPORTS")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_DOCTOR', 'ROLE_RADIOLOGIST', 'ROLE_CLINICAL_DIRECTOR')")
    @Operation(summary = "Listar laudos médicos com filtros opcionais e paginação")
    public ResponseEntity<PageResponse<ReportResponseDTO>> getAll(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) EReportStatus status,
            @RequestParam(required = false) Long studyId,
            @RequestParam(required = false) Long radiologistId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @ParameterObject @PageableDefault(page = 0, size = 10, sort = "createdAt") Pageable pageable) {
        return ResponseEntity.ok(reportService.findAll(search, status, studyId, radiologistId, startDate, endDate, pageable));
    }

    @GetMapping("/{id}")
    @Auditable(action = "GET_REPORT_BY_ID")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_DOCTOR', 'ROLE_RADIOLOGIST', 'ROLE_CLINICAL_DIRECTOR')")
    @Operation(summary = "Obter dados do laudo pelo ID")
    public ResponseEntity<ReportResponseDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(reportService.findById(id));
    }

    @GetMapping("/study/{studyId}")
    @Auditable(action = "GET_REPORTS_BY_STUDY")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_DOCTOR', 'ROLE_RADIOLOGIST', 'ROLE_CLINICAL_DIRECTOR')")
    @Operation(summary = "Listar todos os laudos vinculados a um estudo específico")
    public ResponseEntity<List<ReportResponseDTO>> getByStudyId(@PathVariable Long studyId) {
        return ResponseEntity.ok(reportService.findByStudyId(studyId));
    }

    @PostMapping
    @Auditable(action = "CREATE_REPORT")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_RADIOLOGIST', 'ROLE_CLINICAL_DIRECTOR')")
    @Operation(summary = "Criar novo laudo médico para um exame")
    public ResponseEntity<ReportResponseDTO> create(@Valid @RequestBody ReportRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(reportService.create(request));
    }

    @PutMapping("/{id}")
    @Auditable(action = "UPDATE_REPORT")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_RADIOLOGIST', 'ROLE_CLINICAL_DIRECTOR')")
    @Operation(summary = "Atualizar/editar laudo médico")
    public ResponseEntity<ReportResponseDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody ReportRequestDTO request) {
        return ResponseEntity.ok(reportService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Auditable(action = "DELETE_REPORT")
    @PreAuthorize("hasAuthority('ROLE_ADMIN', 'ROLE_CLINICAL_DIRECTOR')")
    @Operation(summary = "Remover laudo (Apenas ADMIN)")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        reportService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/pdf")
    @Auditable(action = "EXPORT_REPORT_PDF")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_DOCTOR', 'ROLE_RADIOLOGIST', 'ROLE_CLINICAL_DIRECTOR')")
    @Operation(summary = "Exportar laudo médico em formato PDF")
    public ResponseEntity<byte[]> exportPdf(@PathVariable Long id) {
        byte[] pdfBytes = reportService.generateReportPdf(id);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

        String fileName = "laudo-medico-" + id + "-" + now.format(formatter) + ".pdf";
        headers.setContentDispositionFormData("inline", fileName);
        headers.setCacheControl("must-revalidate, post-check=0, pre-check=0");
        return ResponseEntity.ok()
                .headers(headers)
                .body(pdfBytes);
    }
}
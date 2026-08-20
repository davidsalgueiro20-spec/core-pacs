package com.undima.core_pacs.controller;

import com.undima.core_pacs.annotation.Auditable;
import com.undima.core_pacs.dto.PageResponse;
import com.undima.core_pacs.dto.request.StudyRequestDTO;
import com.undima.core_pacs.dto.response.StudyResponseDTO;
import com.undima.core_pacs.service.StudyService;
import com.undima.core_pacs.util.Enum.EStudyStatus;
import com.undima.core_pacs.util.ConstEndpoint;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping(ConstEndpoint.ENDPOINT_BASE_V1 + "studies")
@RequiredArgsConstructor
@Tag(name = "Gestão de Estudos", description = "Gestão de Exames/Estudos DICOM do PACS")
@SecurityRequirement(name = "bearerAuth")
public class StudyController {
    private final StudyService studyService;

    @GetMapping
    @Auditable(action = "LIST_STUDIES")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_DOCTOR', 'ROLE_RADIOLOGIST', 'ROLE_TECHNICIAN')")
    @Operation(summary = "Listar exames com filtros opcionais e paginação")
    public ResponseEntity<PageResponse<StudyResponseDTO>> getAll(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String modality,
            @RequestParam(required = false) EStudyStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @ParameterObject @PageableDefault(page = 0, size = 10, sort = "studyDate") Pageable pageable) {
        return ResponseEntity.ok(studyService.findAll(search, modality, status, startDate, endDate, pageable));
    }

    @GetMapping("/patient/{patientId}")
    @Auditable(action = "LIST_STUDIES_BY_PATIENT")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_DOCTOR', 'ROLE_RADIOLOGIST', 'ROLE_TECHNICIAN')")
    @Operation(summary = "Listar todos os exames associados a um paciente específico")
    public ResponseEntity<PageResponse<StudyResponseDTO>> getByPatient(
            @PathVariable Long patientId,
            @ParameterObject @PageableDefault(page = 0, size = 10, sort = "studyDate") Pageable pageable) {
        return ResponseEntity.ok(studyService.findByPatientId(patientId, pageable));
    }

    @GetMapping("/{id}")
    @Auditable(action = "GET_STUDY_BY_ID")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_DOCTOR', 'ROLE_RADIOLOGIST', 'ROLE_TECHNICIAN')")
    @Operation(summary = "Obter dados do exame pelo ID interno")
    public ResponseEntity<StudyResponseDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(studyService.findById(id));
    }

    @GetMapping("/uid/{studyInstanceUid}")
    @Auditable(action = "GET_STUDY_BY_UID")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_DOCTOR', 'ROLE_RADIOLOGIST', 'ROLE_TECHNICIAN')")
    @Operation(summary = "Obter dados do exame pelo StudyInstanceUID DICOM")
    public ResponseEntity<StudyResponseDTO> getByUid(@PathVariable String studyInstanceUid) {
        return ResponseEntity.ok(studyService.findByStudyInstanceUid(studyInstanceUid));
    }

    @PostMapping
    @Auditable(action = "CREATE_STUDY")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_RADIOLOGIST', 'ROLE_TECHNICIAN')")
    @Operation(summary = "Registrar novo exame no PACS")
    public ResponseEntity<StudyResponseDTO> create(@Valid @RequestBody StudyRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(studyService.create(request));
    }

    @PutMapping("/{id}")
    @Auditable(action = "UPDATE_STUDY")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_RADIOLOGIST', 'ROLE_TECHNICIAN')")
    @Operation(summary = "Atualizar informações de um exame existente")
    public ResponseEntity<StudyResponseDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody StudyRequestDTO request) {
        return ResponseEntity.ok(studyService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Auditable(action = "DELETE_STUDY")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @Operation(summary = "Remover exame do PACS (Apenas ADMIN)")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        studyService.delete(id);
        return ResponseEntity.noContent().build();
    }
}

package com.undima.core_pacs.controller;

import com.undima.core_pacs.annotation.Auditable;
import com.undima.core_pacs.dto.PageResponse;
import com.undima.core_pacs.dto.request.PatientRequestDTO;
import com.undima.core_pacs.dto.response.PatientResponseDTO;
import com.undima.core_pacs.service.PatientService;
import com.undima.core_pacs.util.ConstEndpoint;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(ConstEndpoint.ENDPOINT_BASE_V1 + "patients")
@RequiredArgsConstructor
@Tag(name = "Gestão de Pacientes", description = "Gestão de Pacientes no PACS")
@SecurityRequirement(name = "bearerAuth")
public class PatientController {
    private final PatientService patientService;

    @PostMapping
    @Auditable(action = "CREATE_PATIENT")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_RECEPTIONIST', 'ROLE_DOCTOR')")
    @Operation(summary = "Cadastrar novo paciente em uma instituição")
    public ResponseEntity<PatientResponseDTO> create(@RequestBody @Valid PatientRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(patientService.createPatient(dto));
    }


    @GetMapping("/institution/{institutionId}")
    @Auditable(action = "GET_PATIENT_BY_INSTITUTION")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_RECEPTIONIST', 'ROLE_DOCTOR', 'ROLE_RADIOLOGIST')")
    @Operation(summary = "Listar pacientes de uma instituição de forma paginada")
    public ResponseEntity<PageResponse<PatientResponseDTO>> findByInstitution(
            @PathVariable Long institutionId,
            Pageable pageable) {
        return ResponseEntity.ok(patientService.findPatientsByInstitution(institutionId, pageable));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_RECEPTIONIST', 'ROLE_DOCTOR', 'ROLE_RADIOLOGIST')")
    @Operation(summary = "Buscar paciente por ID interno")
    public ResponseEntity<PatientResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(patientService.findById(id));
    }

    @GetMapping("/institution/{institutionId}/dicom/{patientId}")
    @Auditable(action = "GET_PATIENT_BY_ID_DICOM")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_RECEPTIONIST', 'ROLE_DOCTOR', 'ROLE_RADIOLOGIST')")
    @Operation(summary = "Buscar paciente pelo ID DICOM (Patient ID) na instituição")
    public ResponseEntity<PatientResponseDTO> findByInstitutionAndPatientId(
            @PathVariable Long institutionId,
            @PathVariable String patientId) {
        return ResponseEntity.ok(patientService.findByInstitutionAndPatientId(institutionId, patientId));
    }

    @PutMapping("/{id}")
    @Auditable(action = "UPDATE_PATIENT")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_RECEPTIONIST')")
    @Operation(summary = "Atualizar dados cadastrais do paciente")
    public ResponseEntity<PatientResponseDTO> update(
            @PathVariable Long id,
            @RequestBody @Valid PatientRequestDTO dto) {
        return ResponseEntity.ok(patientService.updatePatient(id, dto));
    }
}

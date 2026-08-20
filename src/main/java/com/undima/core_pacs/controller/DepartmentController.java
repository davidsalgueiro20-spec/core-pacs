package com.undima.core_pacs.controller;
import com.undima.core_pacs.annotation.Auditable;
import com.undima.core_pacs.dto.request.DepartmentRequestDTO;
import com.undima.core_pacs.dto.response.DepartmentResponseDTO;
import com.undima.core_pacs.service.DepartmentService;
import com.undima.core_pacs.util.ConstEndpoint;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(ConstEndpoint.ENDPOINT_BASE_V1 + "departments")
@RequiredArgsConstructor
@Tag(name = "Departamentos", description = "Endpoints para gestão de departamentos")
public class DepartmentController {
    private final DepartmentService departmentService;

    @PostMapping
    @Auditable(action = "CREATE_DEPARTMENT")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @Operation(summary = "Cadastrar novo departamento")
    public ResponseEntity<DepartmentResponseDTO> create(@RequestBody @Valid DepartmentRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(departmentService.createDepartment(dto));
    }

    @GetMapping("/{id}")
    @Auditable(action = "GET_DEPARTMENT_BY_ID")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_DOCTOR', 'ROLE_RADIOLOGIST')")
    @Operation(summary = "Buscar departamento por ID")
    public ResponseEntity<DepartmentResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(departmentService.findDepartmentById(id));
    }

    @GetMapping("/institution/{institutionId}")
    @Auditable(action = "GET_DEPARTMENTS")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_DOCTOR', 'ROLE_RADIOLOGIST')")
    @Operation(summary = "Listar departamentos de uma instituição")
    public ResponseEntity<List<DepartmentResponseDTO>> findByInstitution(@PathVariable Long institutionId) {
        return ResponseEntity.ok(departmentService.findDepartmentsByInstitution(institutionId));
    }

    @PutMapping("/{id}")
    @Auditable(action = "UPDATE_DEPARTMENT")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @Operation(summary = "Atualizar departamento")
    public ResponseEntity<DepartmentResponseDTO> update(@PathVariable Long id, @RequestBody @Valid DepartmentRequestDTO dto) {
        return ResponseEntity.ok(departmentService.updateDepartment(id, dto));
    }
}
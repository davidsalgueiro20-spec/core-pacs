package com.undima.core_pacs.controller;
import com.undima.core_pacs.annotation.Auditable;
import com.undima.core_pacs.dto.PageResponse;
import com.undima.core_pacs.dto.request.InstitutionRequestDTO;
import com.undima.core_pacs.dto.response.InstitutionResponseDTO;
import com.undima.core_pacs.service.InstitutionService;
import com.undima.core_pacs.util.ConstEndpoint;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping(ConstEndpoint.ENDPOINT_BASE_V1 + "institutions")
@RequiredArgsConstructor
@Tag(name = "Instituições", description = "Endpoints para gestão de instituições de saúde")
public class InstitutionController {

    private final InstitutionService institutionService;

    @Hidden
    @PostMapping
    @Auditable(action = "CREATE_INSTITUTION")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @Operation(summary = "Cadastrar nova instituição")
    public ResponseEntity<InstitutionResponseDTO> create(@RequestBody @Valid InstitutionRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(institutionService.createInstitution(dto));
    }

    @GetMapping
    @Auditable(action = "GET_INSTITUTION")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_DOCTOR', 'ROLE_RADIOLOGIST')")
    @Operation(summary = "Listar instituições paginadas")
    public ResponseEntity<PageResponse<InstitutionResponseDTO>> findAll(Pageable pageable) {
        return ResponseEntity.ok(institutionService.findAllInstitutions(pageable));
    }

    @GetMapping("/{id}")
    @Auditable(action = "GET_INSTITUTION_BY_ID")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_DOCTOR', 'ROLE_RADIOLOGIST')")
    @Operation(summary = "Buscar instituição por ID")
    public ResponseEntity<InstitutionResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(institutionService.findInstitutionById(id));
    }

    @PutMapping("/{id}")
    @Auditable(action = "UPDATE_INSTITUTION")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @Operation(summary = "Atualizar dados da instituição")
    public ResponseEntity<InstitutionResponseDTO> update(@PathVariable Long id, @RequestBody @Valid InstitutionRequestDTO dto) {
        return ResponseEntity.ok(institutionService.updateInstitution(id, dto));
    }

    @PostMapping(value = "/{id}/logo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Auditable(action = "UPLOAD_INSTITUTION_LOGO")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @Operation(summary = "Upload do logotipo da instituição")
    public ResponseEntity<InstitutionResponseDTO> uploadLogo(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(institutionService.uploadLogo(id, file));
    }
}

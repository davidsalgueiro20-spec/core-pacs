package com.undima.core_pacs.controller;

import com.undima.core_pacs.annotation.Auditable;
import com.undima.core_pacs.dto.RoleDTO;
import com.undima.core_pacs.util.ConstEndpoint;
import com.undima.core_pacs.util.Enum.ERole;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping(ConstEndpoint.ENDPOINT_BASE_V1 + "roles")
@Tag(name = "Roles", description = "Endpoints para consulta dos perfis de acesso do sistema")
public class RoleController {
    @GetMapping
    @PreAuthorize("hasAnyRole('ROLE_ADMIN')")
    @Auditable(action = "LIST_ROLES")
    @Operation(summary = "Listar todas as roles", description = "Retorna os perfis de acesso disponíveis no Enum para população de formulários no frontend")
    public ResponseEntity<List<RoleDTO>> getAllRoles() {
        List<RoleDTO> roles = Arrays.stream(ERole.values())
                .map(role -> RoleDTO.builder()
                        .name(role.name())
                        .label(role.getLabel())
                        .description(role.getDescription())
                        .build())
                .toList();
        return ResponseEntity.ok(roles);
    }

    @GetMapping("/{name}")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN')")
    @Auditable(action = "GET_ROLE_BY_NAME")
    @Operation(summary = "Obter detalhes de uma role", description = "Retorna as informações de um perfil específico pelo nome do Enum (ex: ROLE_ADMIN)")
    public ResponseEntity<RoleDTO> getRoleByName(@PathVariable String name) {
        try {
            ERole role = ERole.valueOf(name.toUpperCase());
            RoleDTO dto = RoleDTO.builder()
                    .name(role.name())
                    .label(role.getLabel())
                    .description(role.getDescription())
                    .build();
            return ResponseEntity.ok(dto);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
}

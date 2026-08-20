package com.undima.core_pacs.controller;

import com.undima.core_pacs.annotation.Auditable;
import com.undima.core_pacs.dto.PageResponse;
import com.undima.core_pacs.dto.request.UserRequestDTO;
import com.undima.core_pacs.dto.response.UserResponseDTO;
import com.undima.core_pacs.service.UserService;
import com.undima.core_pacs.util.ConstEndpoint;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(ConstEndpoint.ENDPOINT_BASE_V1 + "users")
@RequiredArgsConstructor
@Tag(name = "Gestão de Utilizadores", description = "Endpoints para criação, consulta e controlo de utilizadores")
public class UserController {
    private final UserService userService;

    @PostMapping
    @Auditable(action = "CREATE_USER")
    @Operation(summary = "Criar um novo utilizador no sistema")
    public ResponseEntity<UserResponseDTO> createUser(@Valid @RequestBody UserRequestDTO dto) {
        UserResponseDTO created = userService.createUser(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    @Auditable(action = "LIST_USERS")
    @Operation(summary = "Listar utilizadores com paginação")
    public ResponseEntity<PageResponse<UserResponseDTO>> getAllUsers(
            @PageableDefault(page = 0, size = 10, sort = "id") Pageable pageable) {
        return ResponseEntity.ok(userService.findAll(pageable));
    }

    @GetMapping("/{id}")
    @Auditable(action = "READ_USER")
    @Operation(summary = "Obter detalhes de um utilizador por ID")
    public ResponseEntity<UserResponseDTO> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(userService.findById(id));
    }

    @PatchMapping("/{id}/status")
    @Auditable(action = "CHANGE_USER_STATUS")
    @Operation(summary = "Ativar ou desativar utilizador")
    public ResponseEntity<Void> toggleStatus(@PathVariable Long id, @RequestParam boolean active) {
        userService.toggleUserStatus(id, active);
        return ResponseEntity.noContent().build();
    }
}

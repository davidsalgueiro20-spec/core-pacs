package com.undima.core_pacs.controller;
import com.undima.core_pacs.dto.AuditLogDTO;
import com.undima.core_pacs.entity.AuditLog;
import com.undima.core_pacs.repository.AuditLogRepository;
import com.undima.core_pacs.service.AuditLogService;
import com.undima.core_pacs.util.ConstEndpoint;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping(ConstEndpoint.ENDPOINT_BASE_V1 + "audit-logs")
@RequiredArgsConstructor
@Tag(name = "Audit Logs", description = "Endpoints para consulta de logs de auditoria e rasto de ações no sistema")
@PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_CLINICAL_DIRECTOR')")
public class AuditLogController {
    private final AuditLogService auditLogService;
    private final AuditLogRepository auditLogRepository;

    @GetMapping
    @Operation(summary = "Listar logs de auditoria (Paginado)", description = "Retorna todos os logs de auditoria com suporte a paginação e ordenação")
    public ResponseEntity<Page<AuditLog>> search(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) String module,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @PageableDefault(size = 20, sort = "timestamp", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        Page<AuditLog> logs = auditLogService.findAll(
                username, action, module, status, startDate, endDate, pageable
        );
        return ResponseEntity.ok(logs);
    }
    /*public ResponseEntity<Page<AuditLogDTO>> getAllLogs(
            @PageableDefault(size = 20, sort = "timestamp", direction = Sort.Direction.DESC) Pageable pageable) {

        Page<AuditLogDTO> page = auditLogRepository.findAll(pageable)
                .map(AuditLogDTO::fromEntity);

        return ResponseEntity.ok(page);
    }*/

    @GetMapping("/user/{username}")
    @Operation(summary = "Filtrar por utilizador", description = "Retorna logs de auditoria filtrados pelo username")
    public ResponseEntity<Page<AuditLogDTO>> getLogsByUsername(
            @PathVariable String username,
            @PageableDefault(size = 20, sort = "timestamp", direction = Sort.Direction.DESC) Pageable pageable) {
        Page<AuditLogDTO> page = auditLogRepository.findByUsernameContainingIgnoreCase(username, pageable)
                .map(AuditLogDTO::fromEntity);
        return ResponseEntity.ok(page);
    }

    @GetMapping("/module/{module}")
    @Operation(summary = "Filtrar por módulo", description = "Retorna logs de auditoria filtrados pelo módulo da aplicação")
    public ResponseEntity<Page<AuditLogDTO>> getLogsByModule(
            @PathVariable String module,
            @PageableDefault(size = 20, sort = "timestamp", direction = Sort.Direction.DESC) Pageable pageable) {
        Page<AuditLogDTO> page = auditLogRepository.findByModule(module, pageable)
                .map(AuditLogDTO::fromEntity);
        return ResponseEntity.ok(page);
    }

    @GetMapping("/filter-by-date")
    @Operation(summary = "Filtrar por intervalo de datas", description = "Retorna os logs registrados dentro de um período")
    public ResponseEntity<Page<AuditLogDTO>> getLogsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end,
            @PageableDefault(size = 20, sort = "timestamp", direction = Sort.Direction.DESC) Pageable pageable) {
        Page<AuditLogDTO> page = auditLogRepository.findByTimestampBetween(start, end, pageable)
                .map(AuditLogDTO::fromEntity);
        return ResponseEntity.ok(page);
    }
}

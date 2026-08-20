package com.undima.core_pacs.dto;
import com.undima.core_pacs.entity.AuditLog;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditLogDTO {
    private Long id;
    private String username;
    private String httpMethod;
    private String action;
    private String module;
    private String resource;
    private String detail;
    private String ipAddress;
    private String status;
    private String errorMessage;
    private LocalDateTime timestamp;

    // Método para converter a Entity para DTO
    public static AuditLogDTO fromEntity(AuditLog log) {
        if (log == null) {
            return null;
        }
        return AuditLogDTO.builder()
                .id(log.getId())
                .username(log.getUsername())
                .httpMethod(log.getHttpMethod())
                .action(log.getAction())
                .module(log.getModule())
                .resource(log.getResource())
                .detail(log.getDetail())
                .ipAddress(log.getIpAddress())
                .status(log.getStatus())
                .errorMessage(log.getErrorMessage())
                .timestamp(log.getTimestamp())
                .build();
    }
}

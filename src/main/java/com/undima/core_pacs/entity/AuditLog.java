package com.undima.core_pacs.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "tb_audit_logs")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuditLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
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
    private LocalDateTime timestamp = LocalDateTime.now();

    // Construtor utilitário para eventos internos/sincronização do PACS
    public AuditLog(String action, String module, String resource, String detail, String status) {
        this.action = action;
        this.module = module;
        this.resource = resource;
        this.detail = detail;
        this.status = status;
        this.username = "SYSTEM"; // Padrão para sincronizações automáticas/webhooks
        this.timestamp = LocalDateTime.now();
    }
}

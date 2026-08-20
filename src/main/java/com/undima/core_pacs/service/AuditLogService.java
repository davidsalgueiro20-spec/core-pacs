package com.undima.core_pacs.service;

import com.undima.core_pacs.entity.AuditLog;
import com.undima.core_pacs.repository.AuditLogRepository;
import com.undima.core_pacs.repository.specification.AuditLogSpecification;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    @Async
    public void saveAuditLog(String action, String username, String httpMethod, String resource,
                              String status, String errorMessage, String clientIp) {
        AuditLog auditLog = new AuditLog();
        auditLog.setUsername(username);
        auditLog.setHttpMethod(httpMethod);
        auditLog.setResource(resource);
        auditLog.setStatus(status);
        auditLog.setErrorMessage(errorMessage);
        auditLog.setIpAddress(clientIp);
        auditLog.setTimestamp(LocalDateTime.now());
        auditLog.setAction(action);
        auditLogRepository.save(auditLog);
        log.info("AuditLog salvo no banco: [{}] {} {} -> Status: {}", username, httpMethod, resource);
    }

    @Transactional(readOnly = true)
    public Page<AuditLog> findAll(
            String username,
            String action,
            String module,
            String status,
            LocalDateTime startDate,
            LocalDateTime endDate,
            Pageable pageable
    ) {
        Specification<AuditLog> spec = AuditLogSpecification.filter(
                username, action, module, status, startDate, endDate
        );
        return auditLogRepository.findAll(spec, pageable);
    }
}

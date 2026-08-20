package com.undima.core_pacs.aspect;

import com.undima.core_pacs.annotation.Auditable;
import com.undima.core_pacs.service.AuditLogService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Aspect
@Component
@RequiredArgsConstructor
@Slf4j
public class AuditAspect {
    private final AuditLogService auditLogService;

    // Intercepta APENAS os métodos explicitamente anotados com @Auditable
    @Around("@annotation(auditable)")
    public Object auditMethod(ProceedingJoinPoint joinPoint, Auditable auditable) throws Throwable {
        String action = auditable.action(); //Extrai o valor da action definida na anotação
        String status = "SUCCESS";
        String errorMessage = null;
        Object result = null;

        try {
            result = joinPoint.proceed();
            return result;
        } catch (Throwable ex) {
            status = "ERROR";
            errorMessage = ex.getMessage();
            throw ex;
        } finally {
            //Passa a action para o método interno de processamento
            processAndSaveAudit(action, status, errorMessage);
        }
    }

    private void processAndSaveAudit(String action, String status, String errorMessage) {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes == null) return;
            HttpServletRequest request = attributes.getRequest();
            String httpMethod = request.getMethod();
            String resource = request.getRequestURI();
            String clientIp = getClientIp(request);
            String username = getCurrentUsername();
            //Encaminha a action para o salvamento
            saveAuditLog(action, username, httpMethod, resource, status, errorMessage, clientIp);

        } catch (Exception e) {
            log.error("Falha ao gravar log de auditoria no banco: {}", e.getMessage());
        }
    }

    private void saveAuditLog(String action, String username, String httpMethod, String resource, String status, String errorMessage, String clientIp) {
        auditLogService.saveAuditLog(action, username, httpMethod, resource, status, errorMessage, clientIp);
    }

    private String getCurrentUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            return auth.getName();
        }
        return "ANONYMOUS";
    }

    private String getClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
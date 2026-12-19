package com.undima.core_pacs.license;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.nio.charset.StandardCharsets;

@Component
@RequiredArgsConstructor
public class LicenseInterceptor implements HandlerInterceptor {

    private final LicenseValidatorService licenseValidatorService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // Permitir requisições CORS Preflight (OPTIONS) sem interceptar
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String uri = request.getRequestURI();
        // Rotas isentas do bloqueio de licença (Upload, Recursos Estáticos, Actuator)
        if (isExemptUri(uri)) {
            return true;
        }
        // Validação em tempo real do ficheiro de licença
        if (!licenseValidatorService.isLicenseValid()) {
            // Se for chamada REST/API, devolve JSON 403 padronizado
            if (uri.startsWith("/api/")) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                response.setContentType("application/json");
                response.setCharacterEncoding(StandardCharsets.UTF_8.name());
                String jsonPayload = """
                    {
                      "code": "LICENSE_EXPIRED",
                      "message": "A licença do sistema PACS expirou, é inválida ou foi adulterada.",
                      "redirectUrl": "/license/renew"
                    }
                    """;
                response.getWriter().write(jsonPayload);
                return false;
            }
            // Se for navegação web tradicional, redireciona a página para a renovação
            response.sendRedirect("/license/renew");
            return false;
        }
        return true;
    }

    /**
     * Auxiliar para centralizar a verificação das URIs isentas.
     */
    private boolean isExemptUri(String uri) {
        return uri.startsWith("/license") ||                  // Página Frontend de Renovação
                uri.startsWith("/api/license/upload") ||   // Endpoint do Upload da nova licença
                uri.startsWith("/css/") ||                     // Estilos
                uri.startsWith("/js/") ||                      // Scripts
                uri.startsWith("/assets/") ||                  // Imagens e assets estáticos
                uri.equals("/favicon.ico") ||                  // Favicon
                uri.contains("/actuator/health");              // Health Check do Container/Docker
    }
}
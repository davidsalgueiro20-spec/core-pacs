package com.undima.core_pacs.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.filter.CommonsRequestLoggingFilter;

@Configuration
public class RequestLoggingConfig {
    @Bean
    public CommonsRequestLoggingFilter logFilter() {
        CommonsRequestLoggingFilter filter = new CommonsRequestLoggingFilter();
        filter.setIncludeQueryString(true);   // Inclui query params (ex: ?page=1&status=ACTIVE)
        filter.setIncludePayload(true);       // Inclui o corpo/payload da requisição JSON/XML
        filter.setMaxPayloadLength(10000);    // Limite máximo de carateres do payload no log
        filter.setIncludeHeaders(true);       // Inclui os cabeçalhos HTTP
        filter.setIncludeClientInfo(true);    // Inclui o IP do cliente e sessão HTTP
        filter.setAfterMessagePrefix("--> [REQUEST COMPLETO]: "); // Prefixo da mensagem de log

        return filter;
    }
}

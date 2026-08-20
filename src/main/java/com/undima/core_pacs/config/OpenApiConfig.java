package com.undima.core_pacs.config;

import io.swagger.v3.oas.models.OpenAPI;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI customOpenAPI() {
        final String securitySchemeName = "bearerAuth";

        return new OpenAPI()
                // Define as informações gerais da documentação
                .info(new Info()
                        .title("UNDIMA PACS System API")
                        .version("1.0.0")
                        .description("API REST para gestão de exames médicos, pacientes e relatórios radiológicos.")
                        .contact(new Contact()
                                .name("Suporte Técnico PACS")
                                .email("suporte.tecnico@undima-venza.co.ao"))
                        .license(new License()
                                .name("Proprietária")
                                .url("https://pacs.com")))
                // Ativa a autenticação global por Bearer Token (JWT) no Swagger
                .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))
                .components(new Components()
                        .addSecuritySchemes(securitySchemeName,
                                new SecurityScheme()
                                        .name(securitySchemeName)
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("Insira o token JWT gerado no endpoint de login.")));
    }
}
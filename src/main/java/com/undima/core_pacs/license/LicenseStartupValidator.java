package com.undima.core_pacs.license;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class LicenseStartupValidator {

    private final LicenseValidatorService licenseValidatorService;

    @EventListener(ApplicationReadyEvent.class)
    public void checkLicenseOnStartup() {
        log.info("==================================================");
        log.info("[PACS LICENSE SETUP] A verificar licença do sistema...");

        boolean isAuthorized = licenseValidatorService.isLicenseValid();

        if (isAuthorized) {
            log.info("[PACS LICENSE SETUP] SUCCESS: Licença válida e activa!");
        } else {
            log.warn("[PACS LICENSE SETUP] ATENÇÃO: Licença ausente, expirada ou inválida!");
            log.warn("[PACS LICENSE SETUP] O sistema iniciou em modo RESTRITO.");
            log.warn("[PACS LICENSE SETUP] Aceda à página web para efetuar o upload do ficheiro .lic");
        }
        log.info("==================================================");
    }
}

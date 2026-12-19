package com.undima.core_pacs.license;

import com.undima.core_pacs.dto.LicensePayloadDto;
import com.undima.core_pacs.dto.LicenseStatusResponseDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.security.PublicKey;
import java.security.Signature;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class LicenseValidatorService {

    private final PemPublicKeyLoader publicKeyLoader;
    private final ObjectMapper objectMapper;

    @Value("${app.license.path:/app/config/license.lic}")
    private String licenseFilePath;

    @Value("${app.server.id:SERVER-DEFAULT-01}")
    private String currentServerId;

    public boolean isLicenseValid() {
        try {
            File licenseFile = new File(licenseFilePath);
            if (!licenseFile.exists()) {
                log.error("[LICENÇA] Ficheiro não encontrado no caminho: {}", licenseFilePath);
                return false;
            }
            JsonNode rootNode = objectMapper.readTree(licenseFile);
            String encodedPayload = rootNode.get("payload").asText();
            String encodedSignature = rootNode.get("signature").asText();

            //Validar a assinatura RSA com a chave pública
            PublicKey publicKey = publicKeyLoader.loadPublicKey();
            Signature signature = Signature.getInstance("SHA256withRSA");
            signature.initVerify(publicKey);
            signature.update(encodedPayload.getBytes(StandardCharsets.UTF_8));

            byte[] signatureBytes = Base64.getDecoder().decode(encodedSignature);
            if (!signature.verify(signatureBytes)) {
                log.error("[LICENÇA] FALHA DE CRIPTOGRAFIA: O ficheiro de licença foi adulterado!");
                return false;
            }
            //Mapear o Payload
            byte[] decodedPayloadBytes = Base64.getDecoder().decode(encodedPayload);
            LicensePayloadDto payload = objectMapper.readValue(decodedPayloadBytes, LicensePayloadDto.class);
            //Validar Server ID
            if (!payload.getServerId().equalsIgnoreCase(currentServerId)) {
                log.error("[LICENÇA] INCOMPATIBILIDADE DE HARDWARE: Licença emitida para o ServerID {}, mas o servidor local é {}",
                        payload.getServerId(), currentServerId);
                return false;
            }
            //Validar Expiração
            ZonedDateTime expiresAtLocal = payload.getExpiresAt().atZone(ZoneId.systemDefault());
            String dataExpire = expiresAtLocal.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

            if (Instant.now().isAfter(payload.getExpiresAt())) {
                log.error("[LICENÇA] EXPIRADA: A licença venceu em {}| Expira em (Local): {} (UTC: {})", dataExpire, payload.getExpiresAt());
                return false;
            }
            //log.info("[LICENÇA] Licença válida ativada para o cliente '{}' até {}", payload.getClientCode(), payload.getExpiresAt());
            //ZonedDateTime expiresAtLocal = payload.getExpiresAt().atZone(ZoneId.systemDefault());
            log.info("[LICENÇA] Licença ativa para o cliente '{}' | Expira em (Local): {} (UTC: {})",
                    payload.getClientCode(),
                    dataExpire,
                    payload.getExpiresAt());
            return true;
        } catch (Exception e) {
            log.error("[LICENÇA] Erro crítico ao validar a licença: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Método que Grava o novo ficheiro .lic no disco e revalida o estado da licença em tempo real.
     */
    public LicensePayloadDto saveAndReloadLicense(byte[] licenseBytes) throws Exception {
        Path path = Path.of(licenseFilePath);
        // Garante que a pasta pai existe
        if (path.getParent() != null && !Files.exists(path.getParent())) {
            Files.createDirectories(path.getParent());
        }
        // Sobrescreve o ficheiro license.lic no volume persistente
        Files.write(path, licenseBytes, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        // Valida a nova licença armazenada
        if (!isLicenseValid()) {
            throw new IllegalArgumentException("O ficheiro de licença submetido é inválido, adulterado ou não pertence a este Server ID.");
        }
        // Retorna os dados da licença ativa para confirmação
        JsonNode rootNode = objectMapper.readTree(path.toFile());
        String encodedPayload = rootNode.get("payload").asText();
        byte[] decodedPayloadBytes = Base64.getDecoder().decode(encodedPayload);
        return objectMapper.readValue(decodedPayloadBytes, LicensePayloadDto.class);
    }

    public LicenseStatusResponseDto getCurrentLicenseStatus() {
        try {
            // Método interno que lê/valida a licença guardada em ficheiro
            LicensePayloadDto payload = loadCurrentLicense();
            boolean isValid = isLicenseValid();
            return LicenseStatusResponseDto.fromPayload(payload, isValid);
        } catch (Exception e) {
            log.warn("[LICENÇA] Erro ao obter estado da licença: {}", e.getMessage());
            return new LicenseStatusResponseDto(false, "Desconhecido", null, 0, List.of());
        }
    }

    /**
     * Carrega o ficheiro .lic, valida a assinatura RSA e compara o ServerID.
     * Retorna o LicensePayloadDto se válido, ou null em caso de falha.
     */
    public LicensePayloadDto loadCurrentLicense() {
        try {
            File licenseFile = new File(licenseFilePath);
            if (!licenseFile.exists()) {
                log.error("[LICENÇA] Ficheiro não encontrado no caminho: {}", licenseFilePath);
                return null;
            }
            JsonNode rootNode = objectMapper.readTree(licenseFile);
            if (!rootNode.has("payload") || !rootNode.has("signature")) {
                log.error("[LICENÇA] Estrutura do ficheiro inválida: 'payload' ou 'signature' ausente.");
                return null;
            }
            String encodedPayload = rootNode.get("payload").asText();
            String encodedSignature = rootNode.get("signature").asText();
            // Validar a assinatura RSA com a chave pública
            PublicKey publicKey = publicKeyLoader.loadPublicKey();
            Signature signature = Signature.getInstance("SHA256withRSA");
            signature.initVerify(publicKey);
            signature.update(encodedPayload.getBytes(StandardCharsets.UTF_8));

            byte[] signatureBytes = Base64.getDecoder().decode(encodedSignature);
            if (!signature.verify(signatureBytes)) {
                log.error("[LICENÇA] FALHA DE CRIPTOGRAFIA: O ficheiro de licença foi adulterado!");
                return null;
            }
            // Mapear o Payload
            byte[] decodedPayloadBytes = Base64.getDecoder().decode(encodedPayload);
            LicensePayloadDto payload = objectMapper.readValue(decodedPayloadBytes, LicensePayloadDto.class);
            //Validar Server ID
            if (payload.getServerId() == null || !payload.getServerId().equalsIgnoreCase(currentServerId)) {
                log.error("[LICENÇA] INCOMPATIBILIDADE DE HARDWARE: Licença emitida para o ServerID {}, mas o servidor local é {}",
                        payload.getServerId(), currentServerId);
                return null;
            }
            return payload;
        } catch (Exception e) {
            log.error("[LICENÇA] Erro ao ler/validar o ficheiro de licença: {}", e.getMessage(), e);
            return null;
        }
    }
}

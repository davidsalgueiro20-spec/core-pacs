package com.undima.core_pacs.controller;
import com.undima.core_pacs.dto.LicenseStatusResponseDto;
import com.undima.core_pacs.license.LicenseValidatorService;
import com.undima.core_pacs.dto.LicensePayloadDto;
import com.undima.core_pacs.dto.LicenseUploadResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/license")
@RequiredArgsConstructor
public class LicenseUploadController {

    private final LicenseValidatorService licenseValidatorService;

    @PostMapping("/upload")
    public ResponseEntity<LicenseUploadResponseDto> uploadLicense(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body(
                    new LicenseUploadResponseDto(false, "Por favor, selecione um ficheiro .lic válido.", null, null, null)
            );
        }
        try {
            byte[] bytes = file.getBytes();
            LicensePayloadDto payload = licenseValidatorService.saveAndReloadLicense(bytes);
            LicenseUploadResponseDto response = new LicenseUploadResponseDto(
                    true,
                    "Licença atualizada e revalidada com sucesso!",
                    payload.getClientCode(),
                    payload.getProductCode(),
                    payload.getExpiresAt()
            );
            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    new LicenseUploadResponseDto(false, e.getMessage(), null, null, null)
            );
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    new LicenseUploadResponseDto(false, "Erro interno ao processar a licença: " + e.getMessage(), null, null, null)
            );
        }
    }

    @GetMapping("/status")
    public ResponseEntity<LicenseStatusResponseDto> getLicenseStatus() {
        LicenseStatusResponseDto status = licenseValidatorService.getCurrentLicenseStatus();
        return ResponseEntity.ok(status);
    }
}
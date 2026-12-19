package com.undima.core_pacs.dto;

import java.time.Instant;

public class LicenseUploadResponseDto {

    private boolean success;
    private String message;
    private String clientCode;
    private String productCode;
    private Instant expiresAt;

    public LicenseUploadResponseDto() {}

    public LicenseUploadResponseDto(boolean success, String message, String clientCode, String productCode, Instant expiresAt) {
        this.success = success;
        this.message = message;
        this.clientCode = clientCode;
        this.productCode = productCode;
        this.expiresAt = expiresAt;
    }

    // Getters e Setters
    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getClientCode() { return clientCode; }
    public void setClientCode(String clientCode) { this.clientCode = clientCode; }

    public String getProductCode() { return productCode; }
    public void setProductCode(String productCode) { this.productCode = productCode; }

    public Instant getExpiresAt() { return expiresAt; }
    public void setExpiresAt(Instant expiresAt) { this.expiresAt = expiresAt; }
}

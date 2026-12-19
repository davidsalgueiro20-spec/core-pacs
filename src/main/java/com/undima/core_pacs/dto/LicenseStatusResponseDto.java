package com.undima.core_pacs.dto;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

public record LicenseStatusResponseDto(
        boolean valid,
        String clientCode,
        Instant expiresAt,
        long daysRemaining,
        List<String> features
) {
    public static LicenseStatusResponseDto fromPayload(LicensePayloadDto payload, boolean isValid) {
        if (payload == null) {
            return new LicenseStatusResponseDto(false, "N/A", null, 0, List.of());
        }
        Instant now = Instant.now();
        long days = 0;
        if (payload.getExpiresAt() != null && payload.getExpiresAt().isAfter(now)) {
            days = ChronoUnit.DAYS.between(now, payload.getExpiresAt());
        }
        return new LicenseStatusResponseDto(
                isValid,
                payload.getClientCode(),
                payload.getExpiresAt(),
                days,
                payload.getFeatures() != null ? payload.getFeatures() : List.of()
        );
    }
}
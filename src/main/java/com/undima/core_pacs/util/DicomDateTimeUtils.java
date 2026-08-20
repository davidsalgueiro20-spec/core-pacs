package com.undima.core_pacs.util;

import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

@Slf4j
@UtilityClass
public class DicomDateTimeUtils {
    // Formato padrão DICOM para Data: YYYYMMDD (ex: 20260812)
    private static final DateTimeFormatter DICOM_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");

    /**
     * Converte uma string de data DICOM (YYYYMMDD) para LocalDate.
     * Exemplo: "20260812" -> LocalDate.of(2026, 8, 12)
     */
    public static LocalDate parseDicomDate(String dicomDate) {
        if (!StringUtils.hasText(dicomDate)) {
            return null;
        }
        try {
            String cleanDate = dicomDate.trim();
            return LocalDate.parse(cleanDate, DICOM_DATE_FORMATTER);
        } catch (DateTimeParseException e) {
            log.warn("Erro ao converter data DICOM invalid/formato desconhecido: '{}'", dicomDate);
            return null;
        }
    }

    /**
     * Converte uma string de hora DICOM (HHMMSS ou HHMMSS.FFFFFF) para LocalTime.
     * Exemplo: "143000" ou "143000.123" -> LocalTime.of(14, 30, 0)
     */
    public static LocalTime parseDicomTime(String dicomTime) {
        if (!StringUtils.hasText(dicomTime)) {
            return null;
        }
        try {
            String cleanTime = dicomTime.trim();
            // Trata formatos com fração de segundo (ex: "143000.123456" -> pega os primeiros 6 dígitos)
            if (cleanTime.contains(".")) {
                cleanTime = cleanTime.substring(0, cleanTime.indexOf("."));
            }
            // Completa zeros à direita caso venha apenas "1430" (HHMM)
            if (cleanTime.length() == 4) {
                cleanTime += "00";
            }
            if (cleanTime.length() >= 6) {
                int hours = Integer.parseInt(cleanTime.substring(0, 2));
                int minutes = Integer.parseInt(cleanTime.substring(2, 4));
                int seconds = Integer.parseInt(cleanTime.substring(4, 6));
                return LocalTime.of(hours, minutes, seconds);
            }
            return null;
        } catch (Exception e) {
            log.warn("Erro ao converter hora DICOM: '{}'", dicomTime);
            return null;
        }
    }

    /**
     * Combina a data (YYYYMMDD) e hora (HHMMSS) DICOM em um LocalDateTime.
     */
    public static LocalDateTime parseDicomDateTime(String dicomDate, String dicomTime) {
        LocalDate date = parseDicomDate(dicomDate);
        if (date == null) {
            return null;
        }
        LocalTime time = parseDicomTime(dicomTime);
        if (time == null) {
            // Se a hora não existir ou for inválida, assume o início do dia (00:00:00)
            return date.atStartOfDay();
        }
        return LocalDateTime.of(date, time);
    }
}
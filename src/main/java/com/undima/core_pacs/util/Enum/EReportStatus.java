package com.undima.core_pacs.util.Enum;

public enum EReportStatus {
    DRAFT,      // Rascunho do radiologista
    IN_REVIEW,
    PRELIMINARY, // Laudo preliminar
    FINAL,       // Laudo assinado e finalizado
    AMENDED,
    SIGNED// Laudo retificado/corrigido pós-emissão
}
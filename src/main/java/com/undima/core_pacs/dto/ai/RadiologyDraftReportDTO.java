package com.undima.core_pacs.dto.ai;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RadiologyDraftReportDTO {
    private String studyInstanceUid;
    private String modality;
    // Achados radiológicos detalhados por região/anatomia
    private String findings;
    // Conclusão / Impressão diagnóstica síntese
    private String impression;
    // Recomendações de acompanhamento (ex: repetir em 6 meses, realizar RM)
    private List<String> recommendations;
    // Nível de urgência para triagem
    private UrgencyLevel urgency;
    // Classificação padronizada (ex: BI-RADS 2, LI-RADS 3, PI-RADS 4, se aplicável)
    private String classificationStandard;
    // Nota de aviso legal obrigatória para IA assistida
    private String disclaimer;
    // Metadados de Auditoria e Resiliência
    private String modelUsed;
    // 'true' se tentou o Pro e teve de usar o Flash
    private Boolean fallbackTriggered;
    // Tempo total de resposta em milissegundos
    private Long inferenceTimeMs;

    public enum UrgencyLevel {
        NORMAL,
        ATTENTION_REQUIRED,
        CRITICAL_URGENT
    }
}

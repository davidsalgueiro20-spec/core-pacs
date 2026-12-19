package com.undima.core_pacs.dto.ai;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RadiologyStudyContext {
    private String patientId;
    private String studyInstanceUid;
    private String patientAge;
    private String patientGender;
    private String patientSex;
    private String bodyPart;
    private String modality;          // CR, CT, MR, US, DX
    private String studyDescription;     // Ex: "TC de Tórax sem Contraste"
    private String clinicalHistory;      // Ex: "Tosse persistente há 3 semanas, febre"
    private String previousReport;
    private String comparisonPriorStudy; // Ex: "Comparado com TC de 12/05/2025"

    // Se 'true', usa o Gemini 1.5 Pro; se 'false' ou 'null', usa o Flash por omissão
    private Boolean useAdvancedModel;
}
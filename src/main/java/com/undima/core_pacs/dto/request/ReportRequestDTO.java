package com.undima.core_pacs.dto.request;

import com.undima.core_pacs.util.Enum.EReportStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReportRequestDTO {

    @NotNull(message = "O ID do exame é obrigatório")
    private Long studyId;
    @NotBlank(message = " O UID do estudo é obrigatório")
    private String studyInstanceUid;
    //Campos Estruturados do Laudo Radiológico
    private String clinicalHistory;
    private String technique;
    private String comparisonPriors;
    private String findings;
    @NotBlank(message = "A conclusão/impressão diagnóstica é obrigatória")
    private String conclusion;
    private String recommendations;
    //Usado se o status for AMENDED
    private String addendumText;
    //Metadados do Paciente
    private String patientId;
    private String patientName;
    private String birthDate;
    private String gender;
    private String modality;
    private String studyDate;
    private String processNumber;
    private String referringPhysician;
    private String department;
    //Achados Críticos
    @Builder.Default
    private Boolean isCriticalFinding = false;
    private String criticalFindingRecipient;
    private String criticalFindingMethod;
    private EReportStatus status;
}

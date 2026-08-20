package com.undima.core_pacs.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.undima.core_pacs.entity.Report;
import com.undima.core_pacs.entity.Study;
import com.undima.core_pacs.entity.User;
import com.undima.core_pacs.util.Enum.EReportStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReportResponseDTO {
    private Long id;
    //Dados do Estudo e Paciente
    private Long studyId;
    private String studyInstanceUid;
    private String accessionNumber;
    private String patientId;
    private String patientName;
    private String processNumber;
    private String birthDate;
    private String gender;
    private String modality;
    private String studyDate;
    private String studyDescription;
    private String referringPhysician;
    private String department;
    //Dados do Radiologista
    private Long radiologistId;
    private String radiologistUsername;
    private String radiologistFullName;
    private String medicalLicenseNumber;
    //Corpo do Laudo Estruturado (ACR/DICOM)
    private String clinicalHistory;
    private String technique;
    private String comparisonPriors;
    private String findings;
    private String conclusion;
    private String recommendations;
    private String addendumText;
    //Estado e Versão
    private EReportStatus status;
    private String version;
    //Timestamps e Auditoria
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime signedAt;
    private String signedBy;
    private String amendedBy;
    private LocalDateTime releasedAt;
    private String releasedBy;
    //Achados Críticos
    private Boolean isCriticalFinding;
    private String criticalFindingRecipient;
    private LocalDateTime criticalFindingCommunicatedAt;
    private String criticalFindingMethod;
    //Assinatura e Documento PDF
    private String digitalSignatureHash;

    /**
     * Mapeia a entidade Report para o DTO de resposta.
     */
    public static ReportResponseDTO toResponseDTO(Report report) {
        if (report == null) {
            return null;
        }
        return ReportResponseDTO.builder()
                .id(report.getId())
                // Dados do Estudo
                .studyId(report.getStudy() != null ? report.getStudy().getId() : null)
                .studyInstanceUid(report.getStudyInstanceUid())
                .accessionNumber(report.getAccessionNumber())
                // Dados do Paciente e Exame
                .patientId(report.getPatientId())
                .patientName(report.getPatientName())
                .processNumber(report.getProcessNumber())
                .birthDate(report.getBirthDate())
                .gender(report.getGender())
                .modality(report.getModality())
                .studyDate(report.getStudyDate())
                .studyDescription(report.getStudyDescription())
                .referringPhysician(report.getReferringPhysician())
                .department(report.getDepartment())
                // Dados do Radiologista
                .radiologistId(report.getRadiologist() != null ? report.getRadiologist().getId() : null)
                .radiologistUsername(report.getRadiologistUsername())
                .radiologistFullName(report.getRadiologistName() != null ? report.getRadiologistName()
                        : (report.getRadiologist() != null ? report.getRadiologist().getFullName() : null))
                .medicalLicenseNumber(report.getMedicalLicenseNumber())
                // Corpo Estruturado do Laudo
                .clinicalHistory(report.getClinicalHistory())
                .technique(report.getTechnique())
                .comparisonPriors(report.getComparisonPriors())
                .findings(report.getFindings())
                .conclusion(report.getConclusion())
                .recommendations(report.getRecommendations())
                .addendumText(report.getAddendumText())
                // Estado e Versão
                .status(report.getStatus())
                .version(report.getVersion())
                // Timestamps e Auditoria
                .createdAt(report.getCreatedAt())
                .updatedAt(report.getUpdatedAt())
                .signedAt(report.getSignedAt())
                .signedBy(report.getSignedBy())
                .amendedBy(report.getAmendedBy())
                .releasedAt(report.getReleasedAt())
                .releasedBy(report.getReleasedBy())
                // Achados Críticos
                .isCriticalFinding(report.getIsCriticalFinding())
                .criticalFindingRecipient(report.getCriticalFindingRecipient())
                .criticalFindingCommunicatedAt(report.getCriticalFindingCommunicatedAt())
                .criticalFindingMethod(report.getCriticalFindingMethod())
                // Documento e Assinatura
                .digitalSignatureHash(report.getDigitalSignatureHash())
                .build();
    }
}
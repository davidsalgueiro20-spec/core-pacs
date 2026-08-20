package com.undima.core_pacs.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.undima.core_pacs.entity.Study;
import com.undima.core_pacs.util.Enum.EStudyStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class StudyResponseDTO {
    private Long id;
    private String studyInstanceUid;
    private String orthancStudyId;
    private String accessionNumber;
    private Long patientInternalId;
    private String patientDicomId;
    private String patientFullName;
    private String modalities;
    private String mainModality;
    private String description;
    private LocalDate studyDate;
    private String studyTime;
    private String institutionName;
    private String referringPhysician;
    private Integer numberOfSeries;
    private Integer numberOfInstances;
    private Integer totalReports;
    private EStudyStatus status;
    private Long institutionId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /**
     * Mapeia a entidade Study para o DTO de resposta.
     */
    public static StudyResponseDTO toResponseDTO(Study study) {
        if (study == null) {
            return null;
        }
        return StudyResponseDTO.builder()
                .id(study.getId())
                .studyInstanceUid(study.getStudyInstanceUid())
                .orthancStudyId(study.getOrthancStudyId())
                .accessionNumber(study.getAccessionNumber())
                .patientInternalId(study.getPatient() != null ? study.getPatient().getId() : null)
                .patientDicomId(study.getPatientIdDicom() != null ? study.getPatientIdDicom()
                        : (study.getPatient() != null ? study.getPatient().getPatientId() : null))
                .patientFullName(study.getPatientName() != null ? study.getPatientName()
                        : (study.getPatient() != null ? study.getPatient().getFullName() : null))
                .modalities(study.getModalities())
                .mainModality(study.getMainModality())
                .description(study.getDescription())
                .studyDate(study.getStudyDate())
                .studyTime(study.getStudyTime())
                .institutionName(study.getInstitutionName())
                .referringPhysician(study.getReferringPhysician())
                .numberOfSeries(study.getNumberOfSeries() != null ? study.getNumberOfSeries() : 0)
                .numberOfInstances(study.getNumberOfInstances() != null ? study.getNumberOfInstances() : 0)
                .totalReports(study.getReports() != null ? study.getReports().size() : 0)
                .status(study.getStatus())
                .institutionId(study.getInstitution() != null ? study.getInstitution().getId() : null)
                .createdAt(study.getCreatedAt())
                .updatedAt(study.getUpdatedAt())
                .build();
    }
}
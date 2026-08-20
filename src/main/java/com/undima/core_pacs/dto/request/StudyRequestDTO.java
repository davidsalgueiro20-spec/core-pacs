package com.undima.core_pacs.dto.request;

import com.undima.core_pacs.util.Enum.EStudyStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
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
public class StudyRequestDTO {
    //Identificadores DICOM
    @NotBlank(message = "O StudyInstanceUID (DICOM UID) é obrigatório")
    @Size(max = 128, message = "O StudyInstanceUID não pode exceder 128 caracteres")
    private String studyInstanceUid;
    @Size(max = 64, message = "O ID do estudo no Orthanc não pode exceder 64 caracteres")
    private String orthancStudyId;
    @Size(max = 64, message = "O Accession Number não pode exceder 64 caracteres")
    private String accessionNumber;
    //Dados do Paciente vindo da Tag DICOM
    @Size(max = 64, message = "O Patient ID do DICOM não pode exceder 64 caracteres")
    private String patientIdDicom;
    @Size(max = 128, message = "O nome do paciente no DICOM não pode exceder 128 caracteres")
    private String patientName;
    //Modalidades e Descrição
    @NotBlank(message = "A modalidade é obrigatória (ex: CT, MR, CR, US, DX)")
    @Size(max = 64, message = "A modalidade/modalidades não podem exceder 64 caracteres")
    private String modality; // Aceita modalidade única "CT" ou lista concatenada "CT,MR"
    @Size(max = 255, message = "A descrição não pode exceder 255 caracteres")
    private String description;
    //Detalhes Temporais e Médicos
    @NotNull(message = "A data do estudo é obrigatória")
    private LocalDate studyDate;
    @Size(max = 16, message = "A hora do estudo (Study Time) não pode exceder 16 caracteres")
    private String studyTime;
    @Size(max = 128, message = "O nome da instituição não pode exceder 128 caracteres")
    private String institutionName;
    private String referringPhysician;
    private Integer numberOfSeries;
    private Integer numberOfInstances;
    //Estado
    @NotNull(message = "O status do estudo é obrigatório")
    private EStudyStatus status;
    @NotNull(message = "O ID do paciente cadastrado no sistema é obrigatório")
    private Long patientId;
    private Long institutionId;
}

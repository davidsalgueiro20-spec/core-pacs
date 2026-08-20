package com.undima.core_pacs.dto.response;

import com.undima.core_pacs.entity.Patient;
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
public class PatientResponseDTO {
    private Long id;
    private Long institutionId;
    private String institutionName;
    private String patientId;
    private String fullName;
    private LocalDate birthDate;
    private String gender;
    private String nationalId;
    private LocalDateTime createdAt;

    public static PatientResponseDTO toResponseDTO(Patient patient) {
        if (patient == null) {
            return null;
        }

        return PatientResponseDTO.builder()
                .id(patient.getId())
                .institutionId(patient.getInstitution() != null ? patient.getInstitution().getId() : null)
                .institutionName(patient.getInstitution() != null ? patient.getInstitution().getName() : null)
                .patientId(patient.getPatientId())
                .fullName(patient.getFullName())
                .birthDate(patient.getBirthDate())
                .gender(patient.getGender())
                .nationalId(patient.getNationalId())
                .createdAt(patient.getCreatedAt())
                .build();
    }
}

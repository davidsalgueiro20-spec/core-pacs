package com.undima.core_pacs.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PatientRequestDTO {
    @NotNull(message = "O ID da instituição é obrigatório")
    private Long institutionId;

    @NotBlank(message = "O ID do paciente é obrigatório")
    private String patientId;

    @NotBlank(message = "O nome completo do paciente é obrigatório")
    private String fullName;

    private LocalDate birthDate;
    private String gender; // M, F, O
    private String nationalId; // BI / CPF
}
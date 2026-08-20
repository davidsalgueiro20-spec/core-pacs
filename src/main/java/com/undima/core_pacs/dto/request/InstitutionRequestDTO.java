package com.undima.core_pacs.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InstitutionRequestDTO {
    @NotBlank(message = "O nome da instituição é obrigatório")
    @Size(max = 150, message = "O nome não pode exceder 150 caracteres")
    private String name;

    @Size(max = 50, message = "O código não pode exceder 50 caracteres")
    private String code;

    private String taxId;
    private String email;
    private String phone;
    private String address;
    private Boolean active;
}

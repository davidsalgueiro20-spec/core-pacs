package com.undima.core_pacs.dto.request;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DepartmentRequestDTO {
    @NotNull(message = "O ID da instituição é obrigatório")
    private Long institutionId;

    @NotBlank(message = "O nome do departamento é obrigatório")
    @Size(max = 100, message = "O nome não pode exceder 100 caracteres")
    private String name;

    @NotBlank(message = "O código do departamento é obrigatório")
    @Size(max = 50, message = "O código não pode exceder 50 caracteres")
    private String code;

    private String description;
    private Boolean active;
}

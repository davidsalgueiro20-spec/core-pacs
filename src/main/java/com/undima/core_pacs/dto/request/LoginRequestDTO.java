package com.undima.core_pacs.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginRequestDTO {
    @NotBlank(message = "O username é obrigatório")
    private String username;

    @NotBlank(message = "A password é obrigatória")
    private String password;
}

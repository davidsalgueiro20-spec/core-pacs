package com.undima.core_pacs.dto.request;

import com.undima.core_pacs.util.Enum.ERole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.Set;

@Data
public class UserRequestDTO {
    @NotBlank(message = "O username é obrigatório")
    @Size(min = 3, max = 50, message = "O username deve ter entre 3 e 50 carateres")
    private String username;

    @NotBlank(message = "A password é obrigatória")
    @Size(min = 6, message = "A password deve ter pelo menos 6 carateres")
    private String password;

    @NotBlank(message = "O email é obrigatório")
    @Email(message = "Email inválido")
    private String email;

    @NotBlank(message = "O nome completo é obrigatório")
    private String fullName;

    @NotEmpty(message = "Informe pelo menos um perfil para o utilizador")
    private Set<ERole> roles;
}

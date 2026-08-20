package com.undima.core_pacs.dto.response;

import com.undima.core_pacs.util.Enum.ERole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JwtResponseDTO {
    private String token;
    @Builder.Default
    private String type = "Bearer";
    private String username;
    private Set<ERole> roles;
}

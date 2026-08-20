package com.undima.core_pacs.dto.response;
import com.undima.core_pacs.entity.Institution;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InstitutionResponseDTO {

    private Long id;
    private String name;
    private String code;
    private String taxId;
    private String email;
    private String phone;
    private String address;
    private String logoUrl;
    private Boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static InstitutionResponseDTO toResponseDTO(Institution institution) {
        if (institution == null) {
            return null;
        }

        return InstitutionResponseDTO.builder()
                .id(institution.getId())
                .name(institution.getName())
                .code(institution.getCode())
                .taxId(institution.getTaxId())
                .email(institution.getEmail())
                .phone(institution.getPhone())
                .address(institution.getAddress())
                .logoUrl(institution.getLogoUrl())
                .active(institution.getActive())
                .createdAt(institution.getCreatedAt())
                .updatedAt(institution.getUpdatedAt())
                .build();
    }
}

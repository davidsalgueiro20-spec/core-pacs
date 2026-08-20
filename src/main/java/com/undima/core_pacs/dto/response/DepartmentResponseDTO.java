package com.undima.core_pacs.dto.response;
import com.undima.core_pacs.entity.Department;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DepartmentResponseDTO {

    private Long id;
    private Long institutionId;
    private String institutionName;
    private String name;
    private String code;
    private String description;
    private Boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static DepartmentResponseDTO toResponseDTO(Department department) {
        if (department == null) {
            return null;
        }
        return DepartmentResponseDTO.builder()
                .id(department.getId())
                .institutionId(department.getInstitution().getId())
                .institutionName(department.getInstitution().getName())
                .name(department.getName())
                .code(department.getCode())
                .description(department.getDescription())
                .active(department.getActive())
                .createdAt(department.getCreatedAt())
                .updatedAt(department.getUpdatedAt())
                .build();
    }
}

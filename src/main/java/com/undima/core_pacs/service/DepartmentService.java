package com.undima.core_pacs.service;
import com.undima.core_pacs.dto.request.DepartmentRequestDTO;
import com.undima.core_pacs.dto.response.DepartmentResponseDTO;
import com.undima.core_pacs.entity.Department;
import com.undima.core_pacs.entity.Institution;
import com.undima.core_pacs.repository.DepartmentRepository;
import com.undima.core_pacs.repository.InstitutionRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final InstitutionRepository institutionRepository;

    @Transactional
    public DepartmentResponseDTO createDepartment(DepartmentRequestDTO dto) {
        Institution institution = institutionRepository.findById(dto.getInstitutionId())
                .orElseThrow(() -> new EntityNotFoundException("Instituição não encontrada com o ID: " + dto.getInstitutionId()));

        departmentRepository.findByInstitutionIdAndCode(dto.getInstitutionId(), dto.getCode())
                .ifPresent(d -> {
                    throw new IllegalArgumentException("Já existe um departamento com este código nesta instituição.");
                });

        Department department = Department.builder()
                .institution(institution)
                .name(dto.getName())
                .code(dto.getCode())
                .description(dto.getDescription())
                .active(dto.getActive() != null ? dto.getActive() : true)
                .build();

        Department saved = departmentRepository.save(department);
        return DepartmentResponseDTO.toResponseDTO(saved);
    }

    @Transactional(readOnly = true)
    public List<DepartmentResponseDTO> findDepartmentsByInstitution(Long institutionId) {
        if (!institutionRepository.existsById(institutionId)) {
            throw new EntityNotFoundException("Instituição não encontrada com o ID: " + institutionId);
        }

        return departmentRepository.findByInstitutionId(institutionId)
                .stream()
                .map(DepartmentResponseDTO::toResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public DepartmentResponseDTO findDepartmentById(Long id) {
        return departmentRepository.findById(id)
                .map(DepartmentResponseDTO::toResponseDTO)
                .orElseThrow(() -> new EntityNotFoundException("Departamento não encontrado com o ID: " + id));
    }

    @Transactional
    public DepartmentResponseDTO updateDepartment(Long id, DepartmentRequestDTO dto) {
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Departamento não encontrado com o ID: " + id));

        department.setName(dto.getName());
        department.setDescription(dto.getDescription());
        if (dto.getActive() != null) {
            department.setActive(dto.getActive());
        }

        Department updated = departmentRepository.save(department);
        return DepartmentResponseDTO.toResponseDTO(updated);
    }
}

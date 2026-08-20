package com.undima.core_pacs.service;

import com.undima.core_pacs.dto.PageResponse;
import com.undima.core_pacs.dto.request.PatientRequestDTO;
import com.undima.core_pacs.dto.response.PatientResponseDTO;
import com.undima.core_pacs.entity.Institution;
import com.undima.core_pacs.entity.Patient;
import com.undima.core_pacs.repository.InstitutionRepository;
import com.undima.core_pacs.repository.PatientRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
@RequiredArgsConstructor
public class PatientService {
    private final PatientRepository patientRepository;
    private final InstitutionRepository institutionRepository;

    @Transactional
    public PatientResponseDTO createPatient(PatientRequestDTO dto) {
        // Validar existência da Instituição
        Institution institution = institutionRepository.findById(dto.getInstitutionId())
                .orElseThrow(() -> new EntityNotFoundException("Instituição não encontrada com o ID: " + dto.getInstitutionId()));

        // Validar Unicidade do patientId no contexto da Instituição
        if (patientRepository.existsByInstitutionIdAndPatientId(dto.getInstitutionId(), dto.getPatientId())) {
            throw new IllegalArgumentException("Já existe um paciente cadastrado com o ID " + dto.getPatientId() + " nesta instituição.");
        }

        // Validar Unicidade do Documento (BI/CPF) no contexto da Instituição (se informado)
        if (dto.getNationalId() != null && !dto.getNationalId().isBlank()) {
            if (patientRepository.existsByInstitutionIdAndNationalId(dto.getInstitutionId(), dto.getNationalId())) {
                throw new IllegalArgumentException("Já existe um paciente cadastrado com o documento " + dto.getNationalId() + " nesta instituição.");
            }
        }
        Patient patient = new Patient();
        patient.setInstitution(institution);
        patient.setPatientId(dto.getPatientId());
        patient.setFullName(dto.getFullName());
        patient.setBirthDate(dto.getBirthDate());
        patient.setGender(dto.getGender());
        patient.setNationalId(dto.getNationalId());
        Patient saved = patientRepository.save(patient);
        return PatientResponseDTO.toResponseDTO(saved);
    }

    @Transactional(readOnly = true)
    public PageResponse<PatientResponseDTO> findPatientsByInstitution(Long institutionId, Pageable pageable) {
        if (!institutionRepository.existsById(institutionId)) {
            throw new EntityNotFoundException("Instituição não encontrada com o ID: " + institutionId);
        }

        Page<PatientResponseDTO> page = patientRepository.findByInstitutionId(institutionId, pageable)
                .map(PatientResponseDTO::toResponseDTO);

        return PageResponse.from(page);
    }

    @Transactional(readOnly = true)
    public PatientResponseDTO findById(Long id) {
        return patientRepository.findById(id)
                .map(PatientResponseDTO::toResponseDTO)
                .orElseThrow(() -> new EntityNotFoundException("Paciente não encontrado com o ID: " + id));
    }

    @Transactional(readOnly = true)
    public PatientResponseDTO findByInstitutionAndPatientId(Long institutionId, String patientId) {
        return patientRepository.findByInstitutionIdAndPatientId(institutionId, patientId)
                .map(PatientResponseDTO::toResponseDTO)
                .orElseThrow(() -> new EntityNotFoundException("Paciente não encontrado com o ID DICOM: " + patientId + " nesta instituição."));
    }

    @Transactional
    public PatientResponseDTO updatePatient(Long id, PatientRequestDTO dto) {
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Paciente não encontrado com o ID: " + id));

        patient.setFullName(dto.getFullName());
        patient.setBirthDate(dto.getBirthDate());
        patient.setGender(dto.getGender());
        patient.setNationalId(dto.getNationalId());
        Patient updated = patientRepository.save(patient);
        return PatientResponseDTO.toResponseDTO(updated);
    }
}
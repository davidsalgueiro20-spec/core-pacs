package com.undima.core_pacs.service;

import com.undima.core_pacs.dto.PageResponse;
import com.undima.core_pacs.repository.PatientRepository;
import com.undima.core_pacs.repository.StudyRepository;
import com.undima.core_pacs.repository.specification.StudySpecification;
import com.undima.core_pacs.util.Enum.EStudyStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import com.undima.core_pacs.dto.request.StudyRequestDTO;
import com.undima.core_pacs.dto.response.StudyResponseDTO;
import com.undima.core_pacs.entity.Patient;
import com.undima.core_pacs.entity.Study;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@Slf4j
@RequiredArgsConstructor
public class StudyService {

    private final StudyRepository studyRepository;
    private final PatientRepository patientRepository;

    @Transactional(readOnly = true)
    public PageResponse<StudyResponseDTO> findAll(
            String search,
            String modality,
            EStudyStatus status,
            LocalDateTime startDate,
            LocalDateTime endDate,
            Pageable pageable) {

        Specification<Study> spec = StudySpecification.build(search, modality, status, startDate, endDate, null);
        Page<StudyResponseDTO> page = studyRepository.findAll(spec, pageable)
                .map(StudyResponseDTO::toResponseDTO);
        return PageResponse.from(page);
    }

    @Transactional(readOnly = true)
    public PageResponse<StudyResponseDTO> findByPatientId(Long patientId, Pageable pageable) {
        if (!patientRepository.existsById(patientId)) {
            throw new EntityNotFoundException("Paciente não encontrado com o ID: " + patientId);
        }

        Specification<Study> spec = StudySpecification.build(null, null, null, null, null, patientId);
        Page<StudyResponseDTO> page = studyRepository.findAll(spec, pageable)
                .map(StudyResponseDTO::toResponseDTO);
        return PageResponse.from(page);
    }

    @Transactional(readOnly = true)
    public StudyResponseDTO findById(Long id) {
        Study study = studyRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Exame/Estudo não encontrado com o ID: " + id));
        return StudyResponseDTO.toResponseDTO(study);
    }

    @Transactional(readOnly = true)
    public StudyResponseDTO findByStudyInstanceUid(String uid) {
        Study study = studyRepository.findByStudyInstanceUid(uid)
                .orElseThrow(() -> new EntityNotFoundException("Exame/Estudo não encontrado com o StudyInstanceUID: " + uid));
        return StudyResponseDTO.toResponseDTO(study);
    }

    @Transactional
    public StudyResponseDTO create(StudyRequestDTO request) {
        if (studyRepository.existsByStudyInstanceUid(request.getStudyInstanceUid())) {
            throw new IllegalArgumentException("Já existe um estudo cadastrado com o StudyInstanceUID: " + request.getStudyInstanceUid());
        }

        Patient patient = patientRepository.findById(request.getPatientId())
                .orElseThrow(() -> new EntityNotFoundException("Paciente não encontrado com o ID: " + request.getPatientId()));

        Study study = new Study();
        study.setStudyInstanceUid(request.getStudyInstanceUid());
        study.setAccessionNumber(request.getAccessionNumber());
        study.setMainModality(request.getModality());
        study.setDescription(request.getDescription());
        study.setStudyDate(request.getStudyDate());
        study.setStatus(request.getStatus());
        study.setPatient(patient);

        Study saved = studyRepository.save(study);
        return StudyResponseDTO.toResponseDTO(saved);
    }

    @Transactional
    public StudyResponseDTO update(Long id, StudyRequestDTO request) {
        Study study = studyRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Exame/Estudo não encontrado com o ID: " + id));

        if (!study.getStudyInstanceUid().equals(request.getStudyInstanceUid()) &&
                studyRepository.existsByStudyInstanceUid(request.getStudyInstanceUid())) {
            throw new IllegalArgumentException("Já existe outro estudo cadastrado com o StudyInstanceUID: " + request.getStudyInstanceUid());
        }

        if (!study.getPatient().getId().equals(request.getPatientId())) {
            Patient patient = patientRepository.findById(request.getPatientId())
                    .orElseThrow(() -> new EntityNotFoundException("Paciente não encontrado com o ID: " + request.getPatientId()));
            study.setPatient(patient);
        }

        study.setStudyInstanceUid(request.getStudyInstanceUid());
        study.setAccessionNumber(request.getAccessionNumber());
        study.setMainModality(request.getModality());
        study.setDescription(request.getDescription());
        study.setStudyDate(request.getStudyDate());
        study.setStatus(request.getStatus());

        Study updated = studyRepository.save(study);
        return StudyResponseDTO.toResponseDTO(updated);
    }

    @Transactional
    public void delete(Long id) {
        if (!studyRepository.existsById(id)) {
            throw new EntityNotFoundException("Exame/Estudo não encontrado com o ID: " + id);
        }
        studyRepository.deleteById(id);
    }
}

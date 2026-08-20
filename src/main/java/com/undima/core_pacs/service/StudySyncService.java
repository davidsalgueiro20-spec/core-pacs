package com.undima.core_pacs.service;
import com.undima.core_pacs.dto.orthanc.OrthancSeriesDTO;
import com.undima.core_pacs.dto.orthanc.OrthancStudyDTO;
import com.undima.core_pacs.entity.AuditLog;
import com.undima.core_pacs.entity.Institution;
import com.undima.core_pacs.entity.Patient;
import com.undima.core_pacs.entity.Study;
import com.undima.core_pacs.integration.OrthancApiClient;
import com.undima.core_pacs.repository.AuditLogRepository;
import com.undima.core_pacs.repository.InstitutionRepository;
import com.undima.core_pacs.repository.PatientRepository;
import com.undima.core_pacs.repository.StudyRepository;
import com.undima.core_pacs.util.Enum.EStudyStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ext.javatime.DateTimeParseException;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class StudySyncService {

    private static final DateTimeFormatter DICOM_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");
    private final StudyRepository studyRepository;
    private final PatientRepository patientRepository;
    private final InstitutionRepository institutionRepository;
    private final AuditLogRepository auditLogRepository;
    private final OrthancApiClient orthancApiClient;

    @Transactional
    public Study syncStudyFromOrthanc(OrthancStudyDTO orthancStudy, Long institutionId, String source) {
        Map<String, String> tags = orthancStudy.getMainDicomTagsSafe();
        Map<String, String> patientTags = orthancStudy.getPatientMainDicomTagsSafe();

        String orthancStudyId = orthancStudy.id();
        String studyInstanceUid = tags.get("StudyInstanceUID");
        String rawPatientId = patientTags.getOrDefault("PatientID", tags.get("PatientID"));
        String safePatientId = (rawPatientId != null && !rawPatientId.isBlank()) ? rawPatientId : "UNKNOWN";

        String patientName = patientTags.getOrDefault("PatientName", tags.getOrDefault("PatientName", "Sem Nome"));
        String accessionNumber = tags.getOrDefault("AccessionNumber", "");

        // EXTRAÇÃO DO GÊNERO E DATA DE NASCIMENTO DO PACIENTE
        String patientSex = orthancStudy.getPatientSexSafe();
        LocalDate birthDate = parseDicomDate(orthancStudy.getPatientBirthDateSafe());

        // --- RESOLUÇÃO DA MODALIDADE (COM FALLBACK PARA A SÉRIE) ---
        String mainModality = resolveModality(orthancStudy);
        String modalities = mainModality;

        String description = tags.get("StudyDescription");
        String studyTime = tags.get("StudyTime");
        String referringPhysician = tags.get("ReferringPhysicianName");

        Institution institution = institutionRepository.findById(institutionId)
                .orElseThrow(() -> new IllegalArgumentException("Instituição não encontrada para o ID: " + institutionId));

        String institutionName = tags.getOrDefault("InstitutionName", institution.getName());

        //BUSCA OU CRIA O PACIENTE E ATUALIZA OS DADOS SEMPRE (Garantia de sync para novos e existentes)
        Patient patient = patientRepository.findByInstitutionIdAndPatientId(institutionId, safePatientId)
                .orElseGet(() -> {
                    Patient newPatient = new Patient();
                    newPatient.setInstitution(institution);
                    newPatient.setPatientId(safePatientId);
                    return newPatient;
                });

        // Atualiza campos cadastrais do paciente (corrige registos antigos com null)
        patient.setFullName(patientName);
        if (patientSex != null && !patientSex.isBlank()) {
            patient.setGender(patientSex); // Salva "M", "F", etc.
        }
        if (birthDate != null) {
            patient.setBirthDate(birthDate);
        }

        patient = patientRepository.save(patient);

        // CRIAÇÃO / ATUALIZAÇÃO DO ESTUDO
        Study study = studyRepository.findByOrthancStudyId(orthancStudyId)
                .orElseGet(() -> {
                    Study newStudy = new Study();
                    newStudy.setOrthancStudyId(orthancStudyId);
                    newStudy.setStudyInstanceUid(studyInstanceUid);
                    newStudy.setInstitution(institution);
                    newStudy.setStatus(EStudyStatus.IN_PROGRESS);
                    return newStudy;
                });

        // Garante que a relação com o paciente atualizado fica vinculada
        study.setPatient(patient);

        study.setAccessionNumber(accessionNumber);
        study.setModalities(modalities);       // Salva "MR"
        study.setMainModality(mainModality);   // Salva "MR"
        study.setDescription(description);
        study.setStudyTime(studyTime);
        study.setReferringPhysician(referringPhysician);
        study.setInstitutionName(institutionName);

        study.setPatientIdDicom(safePatientId);
        study.setPatientName(patientName);
        study.setStudyDate(parseDicomDate(tags.get("StudyDate")));
        study.setNumberOfSeries(orthancStudy.getSeriesCount());

        if (study.getStatus() == EStudyStatus.IN_PROGRESS && isStudyComplete(orthancStudy)) {
            study.setStatus(EStudyStatus.COMPLETED);
        }
        Study savedStudy = studyRepository.save(study);
        registerAuditLog(institutionId, orthancStudyId, source, mainModality, safePatientId);
        return savedStudy;
    }

    /**
     * Tenta obter a modalidade do Estudo; se não encontrar, faz a consulta na 1ª Série do Orthanc.
     */
    private String resolveModality(OrthancStudyDTO orthancStudy) {
        //Tenta pegar do DTO do Estudo se estiver presente
        if (orthancStudy.modalities() != null && !orthancStudy.modalities().isEmpty()) {
            return orthancStudy.modalities().get(0);
        }

        //Fallback: Consulta a primeira série do estudo no Orthanc
        if (orthancStudy.series() != null && !orthancStudy.series().isEmpty()) {
            try {
                String firstSeriesId = orthancStudy.series().get(0);
                OrthancSeriesDTO seriesDTO = orthancApiClient.getSeriesById(firstSeriesId);
                if (seriesDTO != null && seriesDTO.getModality() != null) {
                    return seriesDTO.getModality(); // Retorna "MR"
                }
            } catch (Exception e) {
                log.warn("Não foi possível obter a modalidade da série {} no Orthanc: {}", orthancStudy.series().get(0), e.getMessage());
            }
        }
        return "UNKNOWN";
    }

    private LocalDate parseDicomDate(String rawDate) {
        if (rawDate == null || rawDate.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(rawDate.trim(), DICOM_DATE_FORMATTER);
        } catch (DateTimeParseException e) {
            log.warn("Falha ao converter data DICOM inválida: '{}'", rawDate);
            return null;
        }
    }

    private boolean isStudyComplete(OrthancStudyDTO orthancStudy) {
        // Orthanc IsStable indica se o estudo já não recebe imagens há N segundos (definido no orthanc.json)
        return Boolean.TRUE.equals(orthancStudy.isStable());
    }

    private void registerAuditLog(Long institutionId, String orthancStudyId, String source, String modality, String patientId) {
        AuditLog audit = new AuditLog();
        // audit.setInstitutionId(institutionId);
        audit.setAction("STUDY_SYNC");
        audit.setModule("PACS_INTEGRATION");
        audit.setResource("/studies/" + orthancStudyId);
        audit.setUsername("SYSTEM_" + source);
        audit.setStatus("SUCCESS");
        audit.setDetail(String.format("Exame sincronizado via %s | Institution: %d | Modality: %s | PatientID: %s",
                source, institutionId, modality, patientId));
        auditLogRepository.save(audit);
    }
}

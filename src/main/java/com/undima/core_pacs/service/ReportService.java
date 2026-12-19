package com.undima.core_pacs.service;

import com.undima.core_pacs.util.Enum.EStudyStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import com.undima.core_pacs.dto.PageResponse;
import com.undima.core_pacs.dto.request.ReportRequestDTO;
import com.undima.core_pacs.dto.response.ReportResponseDTO;
import com.undima.core_pacs.entity.Report;
import com.undima.core_pacs.entity.Study;
import com.undima.core_pacs.entity.User;
import com.undima.core_pacs.repository.ReportRepository;
import com.undima.core_pacs.repository.StudyRepository;
import com.undima.core_pacs.repository.UserRepository;
import com.undima.core_pacs.util.Enum.EReportStatus;
import com.undima.core_pacs.repository.specification.ReportSpecification;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class ReportService {
    private final ReportRepository reportRepository;
    private final StudyRepository studyRepository;
    private final UserRepository userRepository;
    private final PdfGeneratorService pdfGeneratorService;

    @Transactional(readOnly = true)
    public PageResponse<ReportResponseDTO> findAll(
            String search,
            EReportStatus status,
            Long studyId,
            Long radiologistId,
            LocalDateTime startDate,
            LocalDateTime endDate,
            Pageable pageable) {

        Specification<Report> spec = ReportSpecification.build(search, status, studyId, radiologistId, startDate, endDate);
        Page<ReportResponseDTO> page = reportRepository.findAll(spec, pageable)
        .map(ReportResponseDTO::toResponseDTO);
        return PageResponse.from(page);
    }

    @Transactional(readOnly = true)
    public ReportResponseDTO findById(Long id) {
        Report report = reportRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Laudo não encontrado com o ID: " + id));
        return ReportResponseDTO.toResponseDTO(report);
    }

    @Transactional(readOnly = true)
    public List<ReportResponseDTO> findByStudyId(Long studyId) {
        if (!studyRepository.existsById(studyId)) {
            throw new EntityNotFoundException("Exame não encontrado com o ID: " + studyId);
        }
        return reportRepository.findByStudyId(studyId)
                .stream()
                .map(ReportResponseDTO::toResponseDTO)
                .toList();
    }

    @Transactional
    public ReportResponseDTO create(ReportRequestDTO request) {
        Study study = studyRepository.findById(request.getStudyId())
                .orElseThrow(() -> new EntityNotFoundException("Exame não encontrado com o ID: " + request.getStudyId()));

        User currentUser = getCurrentUser();
        Report report = new Report();
        report.setStudy(study);
        report.setRadiologist(currentUser);
        report.setModality(study.getMainModality());
        // Mapeamento dos campos estruturados do laudo
        mapRequestToReport(request, report);
        // Status inicial (Padrão DRAFT se não informado)
        EReportStatus initialStatus = request.getStatus() != null ? request.getStatus() : EReportStatus.DRAFT;
        report.setStatus(initialStatus);
        // Registro de finalização / assinatura
        if (isFinalStatus(initialStatus)) {
            LocalDateTime now = LocalDateTime.now();
            report.setUpdatedAt(now);
            report.setSignedAt(now);
            report.setSignedBy(currentUser.getFullName());
            // Atualiza status do Estudo no PACS/RIS
            updateStudyStatus(study, EStudyStatus.REPORTED);
        }
        Report saved = reportRepository.save(report);
        log.info("Laudo criado com sucesso. ID: {}, Estudo: {}, Status: {}", saved.getId(), study.getId(), saved.getStatus());
        return ReportResponseDTO.toResponseDTO(saved);
    }

    @Transactional
    public ReportResponseDTO update(Long id, ReportRequestDTO request) {
        Report report = reportRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Laudo não encontrado com o ID: " + id));
        User currentUser = getCurrentUser();
        EReportStatus newStatus = request.getStatus();
        //Mapeia as alterações nos campos estruturados
        mapRequestToReport(request, report);
        //Trata Retificação (AMENDED) caso o laudo já estivesse finalizado
        if (isFinalStatus(report.getStatus())) {
            if (newStatus == null || isFinalStatus(newStatus)) {
                report.setStatus(EReportStatus.AMENDED);
            } else {
                report.setStatus(newStatus);
            }
            report.setAddendumText(request.getAddendumText());
            report.setUpdatedAt(LocalDateTime.now());
            report.setAmendedBy(currentUser.getFullName());
        } else if (newStatus != null) {
            //Transição normal de estado (ex: DRAFT -> FINAL)
            report.setStatus(newStatus);
            if (isFinalStatus(newStatus)) {
                LocalDateTime now = LocalDateTime.now();
                report.setUpdatedAt(now);
                report.setSignedAt(now);
                report.setSignedBy(currentUser.getFullName());
                updateStudyStatus(report.getStudy(), EStudyStatus.REPORTED);
            }
        }
        Report updated = reportRepository.save(report);
        log.info("Laudo atualizado. ID: {}, Status: {}", updated.getId(), updated.getStatus());
        return ReportResponseDTO.toResponseDTO(updated);
    }

    @Transactional
    public void delete(Long id) {
        Report report = reportRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Laudo não encontrado com o ID: " + id));
        if (isFinalStatus(report.getStatus())) {
            throw new IllegalStateException("Não é permitido excluir um laudo que já foi finalizado/assinado.");
        }
        reportRepository.delete(report);
        log.info("Laudo excluído com sucesso. ID: {}", id);
    }

    @Transactional(readOnly = true)
    public byte[] generateReportPdf(Long reportId) {
        Report report = reportRepository.findById(reportId)
                .orElseThrow(() -> new EntityNotFoundException("Laudo não encontrado com o ID: " + reportId));
        return pdfGeneratorService.generateReportPdf(report);
    }

    //Métodos Auxiliares de Mapeamento

    private void mapRequestToReport(ReportRequestDTO request, Report report) {
        report.setStudyInstanceUid(request.getStudyInstanceUid());

        report.setModality(request.getModality());
        report.setBirthDate(request.getBirthDate());
        report.setPatientName(request.getPatientName());
        report.setPatientId(request.getPatientId());
        // Estrutura Médica
        report.setClinicalHistory(request.getClinicalHistory());
        report.setTechnique(request.getTechnique());
        report.setComparisonPriors(request.getComparisonPriors());
        report.setFindings(request.getFindings());
        report.setConclusion(request.getConclusion());
        report.setRecommendations(request.getRecommendations());
        // Metadados de Contexto do Hospital/Paciente
        report.setProcessNumber(request.getProcessNumber());
        report.setReferringPhysician(request.getReferringPhysician());
        report.setDepartment(request.getDepartment());
        // Achados Críticos
        report.setIsCriticalFinding(request.getIsCriticalFinding() != null ? request.getIsCriticalFinding() : false);
        report.setCriticalFindingRecipient(request.getCriticalFindingRecipient());
        report.setCriticalFindingMethod(request.getCriticalFindingMethod());

        if (request.getAddendumText() != null && !request.getAddendumText().isBlank()) {
            report.setAddendumText(request.getAddendumText());
        }
    }

    private User getCurrentUser() {
        if (SecurityContextHolder.getContext().getAuthentication() == null) {
            throw new IllegalStateException("Nenhum contexto de segurança autenticado foi encontrado.");
        }
        String username = SecurityContextHolder.getContext().getAuthentication().getName().trim();
        return userRepository.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new EntityNotFoundException("Usuário autenticado não encontrado: " + username));
    }

    private boolean isFinalStatus(EReportStatus status) {
        return status == EReportStatus.FINAL || status == EReportStatus.SIGNED;
    }

    private void updateStudyStatus(Study study, EStudyStatus newStatus) {
        if (study != null && study.getStatus() != newStatus) {
            study.setStatus(newStatus);
            studyRepository.save(study);
        }
    }
}

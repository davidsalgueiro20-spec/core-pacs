package com.undima.core_pacs.service;

import com.undima.core_pacs.dto.AdminDashboardSummaryDto;
import com.undima.core_pacs.dto.ClinicalDashboardResponseDto;
import com.undima.core_pacs.dto.ClinicalDashboardResponseDto.*;
import com.undima.core_pacs.repository.AuditLogRepository;
import com.undima.core_pacs.repository.ReportRepository;
import com.undima.core_pacs.repository.StudyRepository;
import com.undima.core_pacs.repository.UserRepository;
import com.undima.core_pacs.util.Enum.EReportStatus;
import com.undima.core_pacs.util.Enum.EStudyStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final StudyRepository studyRepository;
    private final ReportRepository reportRepository;
    private final UserRepository userRepository;
    private final AuditLogRepository auditLogRepository;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    /**
     * Obtém e agrega as estatísticas operacionais de exames do PAC Viewer.
     */
    @Transactional(readOnly = true)
    public ClinicalDashboardResponseDto getDashboardStatistics(String startDateStr, String endDateStr) {
        // Trata o intervalo de datas (Rolling window de 7 dias se omitido)
        LocalDate endDate = (endDateStr != null && !endDateStr.isBlank())
                ? LocalDate.parse(endDateStr, DATE_FORMATTER)
                : LocalDate.now();
        LocalDate startDate = (startDateStr != null && !startDateStr.isBlank())
                ? LocalDate.parse(startDateStr, DATE_FORMATTER)
                : endDate.minusDays(7);

        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.atTime(LocalTime.MAX);

        // Consultas agregadas via Repository
        long pending = studyRepository.countByStatusAndCreatedAtBetween(EStudyStatus.COMPLETED, startDateTime, endDateTime);
        long finalizedExams = studyRepository.countByStatusAndCreatedAtBetween(EStudyStatus.REPORTED, startDateTime, endDateTime);
        long totalExams = studyRepository.countByCreatedAtBetween(startDateTime, endDateTime);
        long finalizedReports = reportRepository.countByStatusAndCreatedAtBetween(EReportStatus.FINAL, startDateTime, endDateTime);
        long draftReports = reportRepository.countByStatusAndCreatedAtBetween(EReportStatus.DRAFT, startDateTime, endDateTime);
        // Agrupamento por modalidades (ex: CT, MR, XR, US)
        List<ClinicalDashboardResponseDto.ModalityStatisticDto> modalityStats = studyRepository.findModalityCountsBetween(startDateTime, endDateTime);

        return ClinicalDashboardResponseDto.builder()
                .period(new PeriodDto(startDate.format(DATE_FORMATTER), endDate.format(DATE_FORMATTER)))
                .summary(SummaryDto.builder()
                        .pendingExam(pending)
                        .draftReport(draftReports)
                        .finalizedExam(finalizedExams)
                        .finalizedReport(finalizedReports)
                        .totalExams(totalExams)
                        .build())
                .modalities(modalityStats)
                .build();
    }

    //Para Admin
    @Transactional(readOnly = true)
    public AdminDashboardSummaryDto getAdminDashboardSummary() {
        // Contagens otimizadas diretamente na Base de Dados
        long totalUsers = userRepository.count();
        long activeUsers = userRepository.countByActiveTrue();
        long auditCount = auditLogRepository.count();
        return AdminDashboardSummaryDto.builder()
                .totalUsers(totalUsers)
                .activeUsers(activeUsers)
                .totalAuditLogs(auditCount)
                .build();
    }

}
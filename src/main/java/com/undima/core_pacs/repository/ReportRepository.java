package com.undima.core_pacs.repository;

import com.undima.core_pacs.entity.Report;
import com.undima.core_pacs.util.Enum.EReportStatus;
import com.undima.core_pacs.util.Enum.EStudyStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.LocalDateTime;
import java.util.List;

public interface ReportRepository extends JpaRepository<Report, Long>, JpaSpecificationExecutor<Report> {
    List<Report> findByStudyId(Long studyId);
    long countByStatusAndCreatedAtBetween(EReportStatus status, LocalDateTime startDate, LocalDateTime endDate);
}

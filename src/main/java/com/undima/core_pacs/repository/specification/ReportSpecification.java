package com.undima.core_pacs.repository.specification;

import com.undima.core_pacs.entity.Report;
import com.undima.core_pacs.entity.Study;
import com.undima.core_pacs.entity.User;
import com.undima.core_pacs.util.Enum.EReportStatus;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

public class ReportSpecification {

    public static Specification<Report> build(
            String search,
            EReportStatus status,
            Long studyId,
            Long radiologistId,
            LocalDateTime startDate,
            LocalDateTime endDate) {

        return Specification
                .where(withSearch(search))
                .and(hasStatus(status))
                .and(hasStudyId(studyId))
                .and(hasRadiologistId(radiologistId))
                .and(createdBetween(startDate, endDate));
    }

    private static Specification<Report> withSearch(String search) {
        return (root, query, cb) -> {
            if (!StringUtils.hasText(search)) {
                return cb.conjunction();
            }
            String pattern = "%" + search.toLowerCase().trim() + "%";

            Join<Report, Study> studyJoin = root.join("study", JoinType.LEFT);
            Join<Report, User> radiologistJoin = root.join("radiologist", JoinType.LEFT);

            return cb.or(
                    cb.like(cb.lower(root.get("content")), pattern),
                    cb.like(cb.lower(root.get("impression")), pattern),
                    cb.like(cb.lower(studyJoin.get("accessionNumber")), pattern),
                    cb.like(cb.lower(studyJoin.get("studyInstanceUid")), pattern),
                    cb.like(cb.lower(radiologistJoin.get("fullName")), pattern)
            );
        };
    }

    private static Specification<Report> hasStatus(EReportStatus status) {
        return (root, query, cb) -> status == null ? cb.conjunction() : cb.equal(root.get("status"), status);
    }

    private static Specification<Report> hasStudyId(Long studyId) {
        return (root, query, cb) -> studyId == null ? cb.conjunction() : cb.equal(root.get("study").get("id"), studyId);
    }

    private static Specification<Report> hasRadiologistId(Long radiologistId) {
        return (root, query, cb) -> radiologistId == null ? cb.conjunction() : cb.equal(root.get("radiologist").get("id"), radiologistId);
    }

    private static Specification<Report> createdBetween(LocalDateTime startDate, LocalDateTime endDate) {
        return (root, query, cb) -> {
            if (startDate == null && endDate == null) return cb.conjunction();
            if (startDate != null && endDate != null) return cb.between(root.get("createdAt"), startDate, endDate);
            if (startDate != null) return cb.greaterThanOrEqualTo(root.get("createdAt"), startDate);
            return cb.lessThanOrEqualTo(root.get("createdAt"), endDate);
        };
    }
}

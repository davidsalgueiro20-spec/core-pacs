package com.undima.core_pacs.repository.specification;

import com.undima.core_pacs.entity.Patient;
import com.undima.core_pacs.entity.Study;
import com.undima.core_pacs.util.Enum.EStudyStatus;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

public class StudySpecification {

    public static Specification<Study> build(
            String search,
            String modality,
            EStudyStatus status,
            LocalDateTime startDate,
            LocalDateTime endDate,
            Long patientId) {

        return Specification
                .where(withSearch(search))
                .and(hasModality(modality))
                .and(hasStatus(status))
                .and(createdBetween(startDate, endDate))
                .and(hasPatientId(patientId));
    }

    private static Specification<Study> withSearch(String search) {
        return (root, query, cb) -> {
            if (!StringUtils.hasText(search)) {
                return cb.conjunction();
            }
            String pattern = "%" + search.toLowerCase().trim() + "%";

            Join<Study, Patient> patientJoin = root.join("patient", JoinType.LEFT);

            return cb.or(
                    cb.like(cb.lower(root.get("studyInstanceUid")), pattern),
                    cb.like(cb.lower(root.get("accessionNumber")), pattern),
                    cb.like(cb.lower(root.get("description")), pattern),
                    cb.like(cb.lower(patientJoin.get("fullName")), pattern),
                    cb.like(cb.lower(patientJoin.get("patientId")), pattern)
            );
        };
    }

    private static Specification<Study> hasModality(String modality) {
        return (root, query, cb) -> {
            if (!StringUtils.hasText(modality)) {
                return cb.conjunction();
            }
            return cb.equal(cb.lower(root.get("modality")), modality.toLowerCase().trim());
        };
    }

    private static Specification<Study> hasStatus(EStudyStatus status) {
        return (root, query, cb) -> {
            if (status == null) {
                return cb.conjunction();
            }
            return cb.equal(root.get("status"), status);
        };
    }

    private static Specification<Study> createdBetween(LocalDateTime startDate, LocalDateTime endDate) {
        return (root, query, cb) -> {
            if (startDate == null && endDate == null) {
                return cb.conjunction();
            }
            if (startDate != null && endDate != null) {
                return cb.between(root.get("studyDate"), startDate, endDate);
            }
            if (startDate != null) {
                return cb.greaterThanOrEqualTo(root.get("studyDate"), startDate);
            }
            return cb.lessThanOrEqualTo(root.get("studyDate"), endDate);
        };
    }

    private static Specification<Study> hasPatientId(Long patientId) {
        return (root, query, cb) -> {
            if (patientId == null) {
                return cb.conjunction();
            }
            return cb.equal(root.get("patient").get("id"), patientId);
        };
    }
}

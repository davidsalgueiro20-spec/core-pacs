package com.undima.core_pacs.repository.specification;

import com.undima.core_pacs.entity.AuditLog;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class AuditLogSpecification {
    public static Specification<AuditLog> filter(
            String username,
            String action,
            String module,
            String status,
            LocalDateTime startDate,
            LocalDateTime endDate
    ) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (StringUtils.hasText(username)) {
                predicates.add(criteriaBuilder.equal(
                        criteriaBuilder.lower(root.get("username")),
                        username.toLowerCase().trim()
                ));
            }
            if (StringUtils.hasText(action)) {
                predicates.add(criteriaBuilder.equal(
                        criteriaBuilder.lower(root.get("action")),
                        action.toLowerCase().trim()
                ));
            }
            if (StringUtils.hasText(module)) {
                predicates.add(criteriaBuilder.equal(
                        criteriaBuilder.lower(root.get("module")),
                        module.toLowerCase().trim()
                ));
            }
            if (StringUtils.hasText(status)) {
                predicates.add(criteriaBuilder.equal(
                        criteriaBuilder.lower(root.get("status")),
                        status.toLowerCase().trim()
                ));
            }
            if (startDate != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("timestamp"), startDate));
            }
            if (endDate != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("timestamp"), endDate));
            }
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
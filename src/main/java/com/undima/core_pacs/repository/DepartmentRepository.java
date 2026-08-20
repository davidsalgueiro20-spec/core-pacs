package com.undima.core_pacs.repository;
import com.undima.core_pacs.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DepartmentRepository extends JpaRepository<Department, Long>{
    List<Department> findByInstitutionId(Long institutionId);
    Optional<Department> findByInstitutionIdAndCode(Long institutionId, String code);
}

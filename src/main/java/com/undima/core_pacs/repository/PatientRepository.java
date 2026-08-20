package com.undima.core_pacs.repository;

import com.undima.core_pacs.entity.Patient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;;

@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> , JpaSpecificationExecutor<Patient> {
    Optional<Patient> findByPatientId(String patientId);
    boolean existsByPatientId(String patientId);
    Page<Patient> findByFullNameContainingIgnoreCaseOrPatientIdContainingIgnoreCase(
            String fullName, String patientId, Pageable pageable);

    Page<Patient> findByInstitutionId(Long institutionId, Pageable pageable);

    Optional<Patient> findByInstitutionIdAndPatientId(Long institutionId, String patientId);

    boolean existsByInstitutionIdAndPatientId(Long institutionId, String patientId);

    boolean existsByInstitutionIdAndNationalId(Long institutionId, String nationalId);
}

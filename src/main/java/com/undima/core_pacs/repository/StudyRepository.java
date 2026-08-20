package com.undima.core_pacs.repository;

import com.undima.core_pacs.dto.ClinicalDashboardResponseDto;
import com.undima.core_pacs.entity.Study;
import com.undima.core_pacs.util.Enum.EStudyStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface StudyRepository extends JpaRepository<Study, Long>, JpaSpecificationExecutor<Study> {
    Optional<Study> findByStudyInstanceUid(String studyInstanceUid);
    boolean existsByStudyInstanceUid(String studyInstanceUid);
    Optional<Study> findByOrthancStudyId(String orthancStudyId);
    Optional<Study> findByOrthancStudyIdAndInstitutionId(String orthancStudyId, Long institutionId);
    //Conta exames/estudos filtrados por status em um intervalo de datas.
    long countByStatusAndCreatedAtBetween(EStudyStatus status, LocalDateTime startDate, LocalDateTime endDate);
    //Conta exames/estudos marcados como urgentes em um intervalo de datas.
    //long countByIsCriticalFindingTrueAndCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate);
    //Conta o total de exames/estudos criados em um intervalo de datas.
    long countByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate);

    //Consulta customizada JPQL para agrupar exames por modalidade e instanciar o DTO de projeção diretamente.
    @Query("SELECT new com.undima.core_pacs.dto.ClinicalDashboardResponseDto$ModalityStatisticDto(s.mainModality, COUNT(s)) " +
            "FROM Study s " +
            "WHERE s.createdAt BETWEEN :startDate AND :endDate " +
            "GROUP BY s.mainModality " +
            "ORDER BY COUNT(s) DESC")
    List<ClinicalDashboardResponseDto.ModalityStatisticDto> findModalityCountsBetween(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );
}

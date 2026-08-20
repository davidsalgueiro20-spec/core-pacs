package com.undima.core_pacs.entity;

import com.undima.core_pacs.util.Enum.EReportStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.*;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "reports", indexes = {
        @Index(name = "idx_report_study_instance_uid", columnList = "studyInstanceUid"),
        @Index(name = "idx_report_patient_id", columnList = "patientId"),
        @Index(name = "idx_report_status", columnList = "status")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Report {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    //Vinculação do Estudo e Denormalização DICOM
    @Column(nullable = false)
    private String studyInstanceUid;
    private String patientId;
    private String patientName;
    private String processNumber;
    private String birthDate;
    private String gender;
    private String modality;
    private String accessionNumber;
    private String studyDate;
    private String studyDescription;
    private String referringPhysician;
    private String department;
    //Identificação do Médico Radiologista
    private String radiologistUsername;
    private String radiologistName;
    private String medicalLicenseNumber;
    //Estrutura Padrão do Laudo Radiológico
    @Column(columnDefinition = "TEXT")
    private String clinicalHistory;
    @Column(columnDefinition = "TEXT")
    private String technique;
    @Column(columnDefinition = "TEXT")
    private String comparisonPriors;
    @Column(columnDefinition = "TEXT")
    private String findings;
    @Column(columnDefinition = "TEXT")
    private String conclusion;
    @Column(columnDefinition = "TEXT")
    private String recommendations;
    @Column(columnDefinition = "TEXT")
    private String addendumText;
    //Controle de Ciclo de Vida e Versão
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EReportStatus status;
    private String version = "v1.0";
    //Timestamps e Auditoria
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime signedAt;
    private String signedBy;
    private String amendedBy;
    private LocalDateTime releasedAt;
    private String releasedBy;
    //Achados Críticos (Critical Findings)
    private Boolean isCriticalFinding = false;
    private String criticalFindingRecipient;
    private LocalDateTime criticalFindingCommunicatedAt;
    private String criticalFindingMethod;
    //Assinatura Digital e Cache de Documento
    private String digitalSignatureHash;


    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "study_id", nullable = false, foreignKey = @ForeignKey(name = "fk_report_study"))
    private Study study;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "radiologist_id", nullable = false, foreignKey = @ForeignKey(name = "fk_report_radiologist"))
    private User radiologist;

    //Métodos Utilitários e Lifecycle
    public Institution getInstitution() {
        return this.study != null ? this.study.getInstitution() : null;
    }

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
        if (this.status == null) {
            this.status = EReportStatus.DRAFT;
        }
        if (this.isCriticalFinding == null) {
            this.isCriticalFinding = false;
        }
        if (this.version == null || this.version.isBlank()) {
            this.version = "v1.0";
        }
    }

    @PreUpdate
    public void preUpdate() {this.updatedAt = LocalDateTime.now();}
}
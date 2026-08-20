package com.undima.core_pacs.entity;

import com.undima.core_pacs.util.Enum.EStudyStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "tb_studies", indexes = {
        @Index(name = "idx_study_instance_uid", columnList = "studyInstanceUid"),
        @Index(name = "idx_study_patient_id_dicom", columnList = "patientIdDicom"),
        @Index(name = "idx_study_date", columnList = "studyDate"),
        @Index(name = "idx_study_status", columnList = "status")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Study {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    // DICOM Unique Identifier
    @Column(nullable = false, unique = true)
    private String studyInstanceUid;
    // ID do Estudo no Orthanc UUID interno
    private String orthancStudyId;
    // Número de Acesso do HIS/RIS
    private String accessionNumber;
    private String patientIdDicom;
    private String patientName;
    private String modalities;
    private String mainModality;
    private LocalDate studyDate;
    private String studyTime;
    @Column(columnDefinition = "TEXT")
    private String description;
    private String institutionName;
    private String referringPhysician;
    private Integer numberOfSeries = 0;
    private Integer numberOfInstances = 0;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EStudyStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "patient_id", nullable = false, foreignKey = @ForeignKey(name = "fk_study_patient"))
    private Patient patient;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "institution_id", foreignKey = @ForeignKey(name = "fk_study_institution"))
    private Institution institution;

    @OneToMany(mappedBy = "study", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Report> reports = new ArrayList<>();

    //Lifecycle
    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
        if (this.status == null) {
            this.status = EStudyStatus.IN_PROGRESS;
        }
        if (this.numberOfSeries == null) {
            this.numberOfSeries = 0;
        }
        if (this.numberOfInstances == null) {
            this.numberOfInstances = 0;
        }
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}

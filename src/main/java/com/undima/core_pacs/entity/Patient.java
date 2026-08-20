package com.undima.core_pacs.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
        name = "tb_patients",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_patient_institution_patient_id", columnNames = {"institution_id", "patient_id"}),
                @UniqueConstraint(name = "uk_patient_institution_national_id", columnNames = {"institution_id", "national_id"})
        }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Patient {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "institution_id", nullable = false, foreignKey = @ForeignKey(name = "fk_patient_institution"))
    private Institution institution;

    @Column(name = "patient_id", nullable = false)
    private String patientId;

    @Column(nullable = false)
    private String fullName;

    private LocalDate birthDate;

    private String gender; // M, F, O

    @Column(name = "national_id")
    private String nationalId; // BI / CPF

    @OneToMany(mappedBy = "patient", cascade = CascadeType.ALL)
    private List<Study> studies = new ArrayList<>();

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }
}

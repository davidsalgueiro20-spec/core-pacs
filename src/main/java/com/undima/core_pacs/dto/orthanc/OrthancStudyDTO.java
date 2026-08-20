package com.undima.core_pacs.dto.orthanc;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
public record OrthancStudyDTO(
        @JsonProperty("ID")
        String id,
        @JsonProperty("MainDicomTags")
        Map<String, String> mainDicomTags,
        @JsonProperty("PatientMainDicomTags")
        Map<String, String> patientMainDicomTags,
        @JsonProperty("Series")
        List<String> series,
        @JsonProperty("ParentPatient")
        String parentPatient,
        @JsonProperty("IsStable")
        Boolean isStable,
        @JsonProperty("ModalitiesInStudy")
        List<String> modalities,
        @JsonProperty("LastUpdate")
        String lastUpdate
) {
    /**
     * Helper method defensivo para obter tags principais com fallback para mapa vazio.
     */
    public Map<String, String> getMainDicomTagsSafe() {
        return mainDicomTags != null ? mainDicomTags : Map.of();
    }

    /**
     * Helper method defensivo para obter tags do paciente com fallback para mapa vazio.
     */
    public Map<String, String> getPatientMainDicomTagsSafe() {
        return patientMainDicomTags != null ? patientMainDicomTags : Map.of();
    }

    /**
     * Helper method defensivo para obter a lista de modalidades sem risco de NullPointerException.
     */
    public List<String> getModalitiesSafe() {
        return modalities != null ? modalities : List.of();
    }

    /**
     * Helper method para obter a modalidade principal (primeira do array ou UNKNOWN).
     */
    public String getMainModality() {
        if (modalities != null && !modalities.isEmpty()) {
            return modalities.get(0);
        }
        return "UNKNOWN";
    }

    /**
     * Retorna o número total de séries vinculadas a este estudo.
     */
    public int getSeriesCount() {
        return series != null ? series.size() : 0;
    }

    /**
     * Obtém o Sexo/Gênero do Paciente (Tag DICOM: PatientSex).
     * Procura primeiro em PatientMainDicomTags, depois em MainDicomTags.*
     * */
    public String getPatientSexSafe() {
        String sex = getPatientMainDicomTagsSafe().get("PatientSex");
        if (sex == null || sex.isBlank()) {
            sex = getMainDicomTagsSafe().get("PatientSex");
        }
        return sex;
    }

    /**
     * Obtém a Data de Nascimento do Paciente no formato DICOM YYYYMMDD (Tag DICOM: PatientBirthDate).
     */
    public String getPatientBirthDateSafe() {
        String birthDate = getPatientMainDicomTagsSafe().get("PatientBirthDate");
        if (birthDate == null || birthDate.isBlank()) {
            birthDate = getMainDicomTagsSafe().get("PatientBirthDate");
        }
        return birthDate;
    }
}
package com.undima.core_pacs.dto.orthanc;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
public record OrthancSeriesDTO(
        @JsonProperty("ID") String id,
        @JsonProperty("MainDicomTags") Map<String, String> mainDicomTags,
        @JsonProperty("ParentStudy") String parentStudy
) {
    public String getModality() {
        return mainDicomTags != null ? mainDicomTags.getOrDefault("Modality", "UNKNOWN") : "UNKNOWN";
    }
}
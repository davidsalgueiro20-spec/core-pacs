package com.undima.core_pacs.dto.orthanc;

import com.fasterxml.jackson.annotation.JsonProperty;

public record OrthancUploadResponse(
        @JsonProperty("ID") String id,
        @JsonProperty("Path") String path,
        @JsonProperty("Status") String status,
        @JsonProperty("ParentPatient") String parentPatient,
        @JsonProperty("ParentStudy") String parentStudy,
        @JsonProperty("ParentSeries") String parentSeries
) {
}

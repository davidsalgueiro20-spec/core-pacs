package com.undima.core_pacs.dto;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO de resposta contendo a agregação de dados para o Painel/Dashboard Clínico.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ClinicalDashboardResponseDto {

    private PeriodDto period;
    private SummaryDto summary;
    private List<ModalityStatisticDto> modalities;
    private List<StatusStatisticDto> statuses;
    private List<TimelineStatisticDto> timeline;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class PeriodDto {
        private String startDate;
        private String endDate;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SummaryDto {
        private long totalExams;
        private long pendingExam;
        private long draftReport;
        private long finalizedExam;
        private long finalizedReport;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ModalityStatisticDto {
        private String modality;
        private long count;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class StatusStatisticDto {
        private String status;
        private String label;
        private long count;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class TimelineStatisticDto {
        private String date;
        private long count;
    }
}

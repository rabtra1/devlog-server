package ru.rabtra.devlogcommon.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DailyReportResponse {
    private Long id;
    private Long projectId;
    private Long userId;
    private LocalDate date;
    private String report;
    private String aiGeneratedReport;
}
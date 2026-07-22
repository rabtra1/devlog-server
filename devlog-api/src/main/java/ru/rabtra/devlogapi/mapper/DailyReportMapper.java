package ru.rabtra.devlogapi.mapper;

import org.springframework.stereotype.Component;
import ru.rabtra.devlogcommon.dto.response.DailyReportResponse;
import ru.rabtra.devlogcommon.model.DailyReport;

@Component
public class DailyReportMapper {
    public DailyReportResponse toResponse(DailyReport dailyReport) {
        return DailyReportResponse.builder()
                .id(dailyReport.getId())
                .projectId(dailyReport.getProject().getId())
                .userId(dailyReport.getUser().getId())
                .date(dailyReport.getDate())
                .report(dailyReport.getReport())
                .aiGeneratedReport(dailyReport.getAiGeneratedReport())
                .build();
    }
}

package ru.rabtra.devlogapi.service;

import ru.rabtra.devlogcommon.dto.request.DailyReportRequest;
import ru.rabtra.devlogcommon.dto.response.DailyReportResponse;

import java.time.LocalDate;
import java.util.List;

public interface DailyReportService {
    DailyReportResponse save(DailyReportRequest request);
    DailyReportResponse generateOrGetAiReport(Long reportId, String param);
    DailyReportResponse findById(Long id);
    List<DailyReportResponse> findAllByProjectId(Long projectId);
    List<DailyReportResponse> findAllByProjectIdAndDate(Long projectId, LocalDate date);
    List<DailyReportResponse> findAllByUserId(Long userId);
    DailyReportResponse findByProjectIdAndUserIdAndDate(Long userId, Long projectId, LocalDate date);
}

package ru.rabtra.devlogapi.service.impl;

import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.rabtra.devlogapi.mapper.DailyReportMapper;
import ru.rabtra.devlogapi.repository.ProjectRepository;
import ru.rabtra.devlogapi.repository.ReportRepository;
import ru.rabtra.devlogapi.repository.UserRepository;
import ru.rabtra.devlogapi.service.AiAgentDispatcher;
import ru.rabtra.devlogapi.service.AiReportService;
import ru.rabtra.devlogapi.service.DailyReportService;
import ru.rabtra.devlogcommon.dto.request.DailyReportRequest;
import ru.rabtra.devlogcommon.dto.response.DailyReportResponse;
import ru.rabtra.devlogcommon.model.DailyReport;
import ru.rabtra.devlogcommon.model.Project;
import ru.rabtra.devlogcommon.model.User;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@Slf4j
@Transactional(readOnly = true)
public class DailyReportServiceImpl implements DailyReportService {
    private final ReportRepository reportRepository;
    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;
    private final AiAgentDispatcher aiAgentDispatcher;
    private final DailyReportMapper mapper;

    public DailyReportServiceImpl(ReportRepository reportRepository,
                                  UserRepository userRepository,
                                  ProjectRepository projectRepository,
                                  AiAgentDispatcher aiAgentDispatcher,
                                  DailyReportMapper mapper) {
        this.reportRepository = reportRepository;
        this.userRepository = userRepository;
        this.projectRepository = projectRepository;
        this.aiAgentDispatcher = aiAgentDispatcher;
        this.mapper = mapper;
    }

    @Transactional
    public DailyReportResponse save(DailyReportRequest request) {
        if (reportRepository.existsByProjectIdAndUserIdAndDate(request.getProjectId(), request.getUserId(),
                request.getDate())) {
            log.warn("Report already exists on: userId {}, projectId {}, date {}",
                    request.getUserId(), request.getProjectId(), request.getDate());
            throw new IllegalStateException("Report already exists");
        }

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        Project project = projectRepository.findById(request.getProjectId())
                .orElseThrow(() -> new EntityNotFoundException("Project not found"));

        DailyReport dailyReport = new DailyReport();
        dailyReport.setProject(project);
        dailyReport.setUser(user);
        dailyReport.setDate(request.getDate());
        dailyReport.setReport(request.getReport());

        DailyReport saved = reportRepository.save(dailyReport);
        log.info("Save report with id: {}", saved.getId());
        return mapper.toResponse(saved);
    }

    @Transactional
    public DailyReportResponse generateOrGetAiReport(Long reportId, String param) {
        DailyReport dailyReport = reportRepository.findById(reportId)
                .orElseThrow(() -> new EntityNotFoundException("Could not find report"));
        if (dailyReport.getAiGeneratedReport() != null) {
            return mapper.toResponse(dailyReport);
        }

        AiReportService aiReportService = aiAgentDispatcher.dispatch(param);
        String aiReport = aiReportService.generateReport(dailyReport.getReport());
        if (aiReport == null) {
            log.warn("AI generation failed for report {}", reportId);
            return mapper.toResponse(dailyReport);
        }

        dailyReport.setAiGeneratedReport(aiReport);
        DailyReport saved = reportRepository.save(dailyReport);
        log.info("Save ai generated report with id: {}", dailyReport.getId());
        return mapper.toResponse(saved);
    }

    private List<DailyReportResponse> getResponseList(List<DailyReport> dailyReports) {
        return dailyReports
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    public DailyReportResponse findById(Long id) {
        return reportRepository.findById(id)
                .map(mapper::toResponse)
                .orElseThrow(() -> new EntityNotFoundException("Report not found: " + id));
    }

    public List<DailyReportResponse> findAllByProjectId(Long projectId) {
        return getResponseList(reportRepository.findAllByProjectId(projectId));
    }

    public List<DailyReportResponse> findAllByProjectIdAndDate(Long projectId, LocalDate date) {
        return getResponseList(reportRepository.findAllByProjectIdAndDate(projectId, date));
    }

    public List<DailyReportResponse> findAllByUserId(Long userId) {
        return getResponseList(reportRepository.findAllByUserId(userId));
    }

    public DailyReportResponse findByProjectIdAndUserIdAndDate(Long userId, Long projectId, LocalDate date) {
        Optional<DailyReport> report = reportRepository.findByProjectIdAndUserIdAndDate(projectId, userId, date);
        return report.map(mapper::toResponse)
                .orElseThrow(() -> new EntityNotFoundException("Report was not found"));
    }

}

package ru.rabtra.devlogapi.controller;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.rabtra.devlogcommon.dto.request.DailyReportRequest;
import ru.rabtra.devlogcommon.dto.response.DailyReportResponse;
import ru.rabtra.devlogapi.service.DailyReportService;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/daily-reports")
@RequiredArgsConstructor
public class DailyReportController {
    private final DailyReportService dailyReportService;

    @PostMapping
    public ResponseEntity<DailyReportResponse> create(
            @RequestBody @Valid DailyReportRequest dailyReportRequest
    ) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(dailyReportService.save(dailyReportRequest));

    }

    @PostMapping("/{id}/ai")
    public ResponseEntity<DailyReportResponse> generateAiReport(@PathVariable Long id) {
        try {
            DailyReportResponse response = dailyReportService.generateOrGetAiReport(id);
            if (response == null) {
                return ResponseEntity.status(503).build();
            }

            if (response.getAiGeneratedReport() == null) {
                return ResponseEntity.status(503).body(response);
            }

            return ResponseEntity.ok(response);

        } catch (EntityNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<DailyReportResponse> get(@PathVariable Long id) {
        return ResponseEntity.ok(dailyReportService.findById(id));
    }

    @GetMapping("/projects/{id}")
    public ResponseEntity<List<DailyReportResponse>> getByProjectId(@PathVariable Long id) {
        return ResponseEntity.ok(dailyReportService.findAllByProjectId(id));
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<List<DailyReportResponse>> getByUserId(@PathVariable Long id) {
        return ResponseEntity.ok(dailyReportService.findAllByUserId(id));
    }

    @GetMapping("/projects/{id}/date/{date}")
    public ResponseEntity<List<DailyReportResponse>> getByProjectIdAndDate(
            @PathVariable Long id,
            @PathVariable LocalDate date
    ) {
        return ResponseEntity.ok(dailyReportService.findAllByProjectIdAndDate(id, date));
    }

    @GetMapping("/users/{userId}/projects/{projectId}/date/{date}")
    public ResponseEntity<DailyReportResponse> getCurrent(
            @PathVariable Long userId,
            @PathVariable Long projectId,
            @PathVariable LocalDate date
    ) {
        return ResponseEntity.ok(dailyReportService.findByProjectIdAndUserIdAndDate(userId, projectId, date));
    }
}

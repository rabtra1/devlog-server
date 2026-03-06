package ru.rabtra.devlogcommon.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import ru.rabtra.model.DailyReport;
import ru.rabtra.model.Project;
import ru.rabtra.model.User;
import ru.rabtra.repository.ProjectRepository;
import ru.rabtra.repository.ReportRepository;
import ru.rabtra.repository.UserRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
public class ReportRepositoryTest {

    @Autowired
    private ReportRepository reportRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private UserRepository userRepository;

    private static final String REPORT_JSON = """
            {
              "tasks": [
                {"title": "Fix login bug", "status": "done"},
                {"title": "Write unit tests", "status": "in_progress"}
              ],
              "blockers": "None",
              "mood": "good"
            }
            """;

    private User savedUser() {
        return userRepository.save(User.builder()
                .telegramId(3721621731L)
                .name("Rabtra")
                .build());
    }

    private Project savedProject() {
        Project project = new Project();
        project.setName("DevLog");
        project.setToken("secret-token-123");
        project.setCreatedAt(LocalDateTime.now());
        return projectRepository.save(project);
    }

    private DailyReport buildReport(Project project, User user, LocalDate date) {
        DailyReport report = new DailyReport();
        report.setProject(project);
        report.setUser(user);
        report.setDate(date);
        report.setReport(REPORT_JSON);
        return report;
    }

    @Test
    void saveAndDeleteReportTest() {
        DailyReport report = buildReport(savedProject(), savedUser(), LocalDate.now());

        DailyReport saved = reportRepository.save(report);
        assertNotNull(saved);
        assertNotNull(saved.getId());
        assertEquals(REPORT_JSON, saved.getReport());

        reportRepository.delete(saved);
        Optional<DailyReport> deleted = reportRepository.findById(saved.getId());
        assertTrue(deleted.isEmpty());
    }

    @Test
    void findByIdTest() {
        DailyReport report = buildReport(savedProject(), savedUser(), LocalDate.now());

        DailyReport saved = reportRepository.save(report);
        assertNotNull(saved);

        Optional<DailyReport> found = reportRepository.findById(saved.getId());
        assertTrue(found.isPresent());
        assertEquals(saved.getId(), found.get().getId());
        assertEquals(saved.getReport(), found.get().getReport());
    }

    @Test
    void updateReportTest() {
        DailyReport report = buildReport(savedProject(), savedUser(), LocalDate.now());

        DailyReport saved = reportRepository.save(report);
        assertNotNull(saved);

        String updatedJson = """
                {
                  "tasks": [
                    {"title": "Fix login bug", "status": "done"}
                  ],
                  "blockers": "Deploy issues",
                  "mood": "neutral"
                }
                """;

        saved.setReport(updatedJson);
        DailyReport updated = reportRepository.save(saved);

        assertEquals(saved.getId(), updated.getId());
        assertEquals(updatedJson, updated.getReport());

        Optional<DailyReport> found = reportRepository.findById(saved.getId());
        assertTrue(found.isPresent());
        assertEquals(updatedJson, found.get().getReport());
    }

    @Test
    void existsByProjectIdAndUserIdAndDateExistsTest() {
        User user = savedUser();
        Project project = savedProject();
        LocalDate date = LocalDate.now();

        DailyReport report = buildReport(project, user, date);
        reportRepository.save(report);

        boolean exists = reportRepository.existsByProjectIdAndUserIdAndDate(
                project.getId(), user.getId(), date);
        assertTrue(exists);
    }

    @Test
    void existsByProjectIdAndUserIdAndDateNotExistsTest() {
        User user = savedUser();
        Project project = savedProject();

        boolean exists = reportRepository.existsByProjectIdAndUserIdAndDate(
                project.getId(), user.getId(), LocalDate.now());
        assertFalse(exists);
    }

    @Test
    void existsByProjectIdAndUserIdAndDateWrongDateTest() {
        User user = savedUser();
        Project project = savedProject();
        LocalDate date = LocalDate.now();

        DailyReport report = buildReport(project, user, date);
        reportRepository.save(report);

        boolean exists = reportRepository
                .existsByProjectIdAndUserIdAndDate(project.getId(), user.getId(), date.minusDays(1));
        assertFalse(exists);
    }
}
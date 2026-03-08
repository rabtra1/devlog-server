package ru.rabtra.devlogcommon.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.rabtra.devlogcommon.dto.DailyReportDto;
import ru.rabtra.devlogcommon.model.DailyReport;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReportRepository extends JpaRepository<DailyReport, Long> {
    boolean existsByProjectIdAndUserIdAndDate(Long projectId, Long userId, LocalDate date);

    @Query("""
    SELECT new ru.rabtra.devlogcommon.dto.DailyReportDto(u.id, u.name, u.telegramId, d.date, d.report)
    FROM DailyReport d
    JOIN d.user u
    WHERE d.project.id = :projectId
    ORDER BY d.date DESC
    """)
    List<DailyReportDto> findDailyReportsByProjectId(@Param("projectId") Long projectId);

    List<DailyReport> findAllByProjectId(Long projectId);
    List<DailyReport> findAllByUserId(Long userId);
    List<DailyReport> findAllByProjectIdAndDate(Long projectId, LocalDate date);
    Optional<DailyReport> findByProjectIdAndUserIdAndDate(Long projectId, Long userId, LocalDate date);
}

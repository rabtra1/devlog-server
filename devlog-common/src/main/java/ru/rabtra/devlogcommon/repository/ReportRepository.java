package ru.rabtra.devlogcommon.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.rabtra.devlogcommon.model.DailyReport;

import java.time.LocalDate;

@Repository
public interface ReportRepository extends JpaRepository<DailyReport, Long> {
    boolean existsByProjectIdAndUserIdAndDate(Long projectId, Long userId, LocalDate date);
}

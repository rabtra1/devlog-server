package ru.rabtra.devlogcommon.dto;

import java.time.LocalDate;

public record DailyReportDto(
    Long userId,
    String userName,
    Long userTelegramId,
    LocalDate reportDate,
    String report
) {
}

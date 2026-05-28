package ru.rabtra.devlogcommon.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DailyReportRequest {
    @NotNull(message = "Project ID cannot be null.")
    @Positive(message = "Project ID must be positive.")
    private Long projectId;

    @NotNull(message = "User ID cannot be null.")
    @Positive(message = "User ID must be positive.")
    private Long userId;

    @NotNull(message = "Date cannot be null.")
    private LocalDate date;

    @NotBlank(message = "Report cannot be empty.")
    private String report;
}

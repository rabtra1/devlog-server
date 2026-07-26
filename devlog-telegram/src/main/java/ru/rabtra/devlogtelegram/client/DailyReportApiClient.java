package ru.rabtra.devlogtelegram.client;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import ru.rabtra.devlogcommon.dto.response.DailyReportResponse;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Slf4j
public class DailyReportApiClient {
    private final RestClient restClient;

    public List<DailyReportResponse> getByUserId(Long userId) {
        return restClient.get()
                .uri("/api/daily-reports/users/{id}", userId)
                .retrieve()
                .body(new ParameterizedTypeReference<>(){});
    }

    public Optional<DailyReportResponse> getByReportId(Long id) {
        try {
            return Optional.ofNullable(restClient.get()
                    .uri("/api/daily-reports/{id}", id)
                    .retrieve()
                    .body(DailyReportResponse.class));
        } catch (HttpClientErrorException.NotFound e) {
            log.warn("Failed to find a report with id {}", id, e);
            return Optional.empty();
        }
    }

    public ResponseEntity<DailyReportResponse> generateAi(Long reportId) {
        try {
            return restClient.post()
                    .uri("/api/daily-reports/{reportId}/ai", reportId)
                    .retrieve()
                    .toEntity(DailyReportResponse.class);
        } catch (RestClientException ex) {
            log.error("Failed to generate ai-powered report with id {}", reportId, ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}

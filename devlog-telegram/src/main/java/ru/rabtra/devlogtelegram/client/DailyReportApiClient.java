package ru.rabtra.devlogtelegram.client;

import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import ru.rabtra.devlogcommon.dto.response.DailyReportResponse;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DailyReportApiClient {
    private final RestClient restClient;

    public List<DailyReportResponse> getByUserId(Long userId) {
        return restClient.get()
                .uri("/api/daily-reports/users/{id}", userId)
                .retrieve()
                .body(new ParameterizedTypeReference<>(){});
    }
}

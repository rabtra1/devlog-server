package ru.rabtra.devlogtelegram.client.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import ru.rabtra.devlogcommon.dto.response.DailyReportResponse;
import ru.rabtra.devlogtelegram.client.AiClient;

@Component
@Slf4j
public class GigaChatAiClientImpl extends AiClient {

    private static final String AGENT_NAME = "GigaChat (RU)";
    private static final String AGENT_ID = "gigachat";

    public GigaChatAiClientImpl(RestClient restClient) {
        super(AGENT_NAME, AGENT_ID, restClient);
    }

    @Override
    public ResponseEntity<DailyReportResponse> getAiReport(Long reportId) {
        try {
            return restClient.post()
                    .uri("api/daily-reports/{reportId}/ai?model={modelParam}", reportId, AGENT_ID)
                    .retrieve()
                    .toEntity(DailyReportResponse.class);
        } catch (RestClientException ex) {
            log.error("Failed to generate ai-powered report with id {}. Agent: {}", reportId, AGENT_NAME, ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}

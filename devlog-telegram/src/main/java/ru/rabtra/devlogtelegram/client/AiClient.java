package ru.rabtra.devlogtelegram.client;

import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;
import ru.rabtra.devlogcommon.dto.response.DailyReportResponse;

public abstract class AiClient {
    protected final String agentName;
    protected final String agentId;
    protected final RestClient restClient;

    public AiClient(String agentName, String agentId, RestClient restClient) {
        this.agentName = agentName;
        this.agentId = agentId;
        this.restClient = restClient;
    }

    public abstract ResponseEntity<DailyReportResponse> getAiReport(Long reportId);
    public String getName() {
        return agentName;
    }

    public String getId() {
        return agentId;
    }
}

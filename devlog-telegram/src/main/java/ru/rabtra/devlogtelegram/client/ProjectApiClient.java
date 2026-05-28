package ru.rabtra.devlogtelegram.client;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import ru.rabtra.devlogcommon.dto.request.CreateProjectRequest;
import ru.rabtra.devlogcommon.dto.response.ProjectResponse;


@Component
@RequiredArgsConstructor
public class ProjectApiClient {
    private final RestClient restClient;

    public ProjectResponse createProject(CreateProjectRequest createProjectRequest) {
        return restClient.post()
                .uri("/api/projects")
                .body(createProjectRequest)
                .retrieve()
                .body(ProjectResponse.class);
    }
}

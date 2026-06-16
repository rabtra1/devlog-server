package ru.rabtra.devlogtelegram.client;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import ru.rabtra.devlogcommon.dto.request.CreateProjectRequest;
import ru.rabtra.devlogcommon.dto.response.ProjectResponse;
import ru.rabtra.devlogcommon.model.Role;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ProjectApiClient {
    private final RestClient restClient;

    public ProjectResponse createProject(CreateProjectRequest createProjectRequest) {
        System.out.println("Sending to /api/projects: {}" + createProjectRequest);
        return restClient.post()
                .uri("/api/projects")
                .body(createProjectRequest)
                .retrieve()
                .body(ProjectResponse.class);
    }

    public Role getRole(Long projectId, Long telegramId) {
        return restClient.get()
                .uri("/api/projects/{id}/members/{telegramId}/role", projectId, telegramId)
                .retrieve()
                .body(Role.class);
    }

    public Optional<ProjectResponse> getProject(Long projectId) {
        return Optional.ofNullable(restClient.get()
                .uri("/api/projects/{id}", projectId)
                .retrieve()
                .body(ProjectResponse.class));
    }
}

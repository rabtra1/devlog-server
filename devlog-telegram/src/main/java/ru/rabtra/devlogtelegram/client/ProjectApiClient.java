package ru.rabtra.devlogtelegram.client;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import ru.rabtra.devlogcommon.dto.ProjectMemberDto;
import ru.rabtra.devlogcommon.dto.request.CreateProjectRequest;
import ru.rabtra.devlogcommon.dto.response.ProjectResponse;
import ru.rabtra.devlogcommon.model.Role;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Slf4j
public class ProjectApiClient {
    private final RestClient restClient;

    public ResponseEntity<ProjectResponse> createProject(CreateProjectRequest createProjectRequest) {
        try {
            return restClient.post()
                    .uri("/api/projects")
                    .body(createProjectRequest)
                    .retrieve()
                    .toEntity(ProjectResponse.class);
        } catch(RestClientException ex) {
            log.error("Error calling createProject API: {}", ex.getMessage());
            return ResponseEntity.status(503).build();
        }
    }

    public Boolean kickDeveloper(Long projectId, Long userId) {
        return restClient.delete()
                .uri("/api/projects/{projectId}/members/{userId}", projectId, userId)
                .retrieve()
                .body(Boolean.class);
    }

    public Role getRole(Long projectId, Long telegramId) {
        return restClient.get()
                .uri("/api/projects/{id}/members/{telegramId}/role", projectId, telegramId)
                .retrieve()
                .body(Role.class);
    }

    public Optional<ProjectResponse> getProject(Long projectId) {
        try {
            return Optional.ofNullable(restClient.get()
                    .uri("/api/projects/{id}", projectId)
                    .retrieve()
                    .body(ProjectResponse.class));
        } catch (HttpClientErrorException.NotFound e) {
            return Optional.empty();
        }
    }

    public List<ProjectMemberDto> getProjectMembers(Long projectId) {
        return restClient.get()
                .uri("/api/projects/{id}/members", projectId)
                .retrieve()
                .body(new ParameterizedTypeReference<>(){});
    }
}

package ru.rabtra.devlogtelegram.client;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import ru.rabtra.devlogcommon.dto.ProjectMemberDto;
import ru.rabtra.devlogcommon.dto.request.CreateProjectRequest;
import ru.rabtra.devlogcommon.dto.response.ProjectResponse;
import ru.rabtra.devlogcommon.dto.response.UserResponse;
import ru.rabtra.devlogcommon.model.Role;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Slf4j
public class ProjectApiClient {
    private final RestClient restClient;

    public void createProject(CreateProjectRequest createProjectRequest) {
        restClient.post()
                .uri("/api/projects")
                .body(createProjectRequest)
                .retrieve()
                .body(ProjectResponse.class);
    }

    public boolean kickDeveloper(Long projectId, Long userId) {
        Boolean response = restClient.delete()
                .uri("/api/projects/{projectId}/members/{userId}", projectId, userId)
                .retrieve()
                .body(Boolean.class);
        return response != null ? response : false;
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

    public void addDeveloper(Long userId, Long projectId) {
        restClient.post()
                .uri("api/projects/user/{userId}/project/{projectId}/members", userId, projectId)
                .retrieve()
                .body(UserResponse.class);
    }

    public Optional<ProjectResponse> findByToken(String token) {
        try {
            ProjectResponse response = restClient.get()
                    .uri("api/projects/token?projectToken={projectToken}", token)
                    .retrieve()
                    .body(ProjectResponse.class);
            return Optional.ofNullable(response);
        } catch (HttpClientErrorException.NotFound notFound) {
            return Optional.empty();
        }
    }
}

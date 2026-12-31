package ru.rabtra.devlogtelegram.client;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import ru.rabtra.devlogcommon.dto.UserProjectDto;
import ru.rabtra.devlogcommon.dto.request.UserRequest;
import ru.rabtra.devlogcommon.dto.response.UserResponse;

import java.util.List;
import java.util.Optional;

@Component
@Slf4j
@RequiredArgsConstructor
public class UserApiClient {
    private final RestClient restClient;

    public void save(UserRequest userRequest) {
        restClient.post()
                .uri("api/users")
                .body(userRequest)
                .retrieve()
                .body(UserResponse.class);
    }

    public Optional<UserResponse> findByTelegramId(Long telegramId) {
        try {
            return Optional.ofNullable(restClient.get()
                    .uri("api/users/telegram/{telegram_id}", telegramId)
                    .retrieve()
                    .body(UserResponse.class));
        } catch (HttpClientErrorException.NotFound e) {
            return Optional.empty();
        }
    }

    public List<UserProjectDto> getUserProjects(Long userId) {
        return restClient.get()
                .uri("api/users/{user_id}/projects", userId)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }

    public Optional<UserResponse> findByUserId(Long userId) {
        try {
            return Optional.ofNullable(restClient.get()
                    .uri("api/users/{id}", userId)
                    .retrieve()
                    .body(UserResponse.class));
        } catch (HttpClientErrorException.NotFound e) {
            return Optional.empty();
        }
    }

    public boolean checkIfUserIsDeveloper(Long userId) {
        Boolean response = restClient.get()
                .uri("/api/users/{userId}/isDev", userId)
                .retrieve()
                .body(Boolean.class);
        return response != null ? response : false;
    }

    public Optional<Long> getTeamleadChatId(String projectToken) {
        try {
            Long response = restClient.get()
                    .uri("/api/users/{projectToken}/teamlead", projectToken)
                    .retrieve()
                    .body(Long.class);
            return Optional.ofNullable(response);
        } catch (HttpClientErrorException.NotFound notFound) {
            return Optional.empty();
        }
    }
}

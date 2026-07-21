package ru.rabtra.devlogtelegram.client;

import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import ru.rabtra.devlogcommon.dto.UserProjectDto;
import ru.rabtra.devlogcommon.dto.response.UserResponse;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class UserApiClient {
    private final RestClient restClient;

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
                .body(new ParameterizedTypeReference<>() {
                });
    }

    public Optional<UserResponse> findByUserId(Long userId) {
        try {
            return Optional.ofNullable(restClient.get()
                    .uri("api/users/{id}", userId)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {}));
        } catch (HttpClientErrorException.NotFound e) {
            return Optional.empty();
        }
    }
}

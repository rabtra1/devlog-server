package ru.rabtra.devlogtelegram.client;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import ru.rabtra.devlogcommon.dto.response.UserResponse;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class UserApiClient {
    private final RestClient restClient;

    public Optional<UserResponse> findByTelegramId(Long telegramId) {
        return Optional.ofNullable(restClient.get()
                .uri("api/users/telegram/{telegram_id}", telegramId)
                .retrieve()
                .body(UserResponse.class));
    }
}

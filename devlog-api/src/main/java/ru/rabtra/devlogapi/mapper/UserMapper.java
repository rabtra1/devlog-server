package ru.rabtra.devlogapi.mapper;

import org.springframework.stereotype.Component;
import ru.rabtra.devlogcommon.dto.request.UserRequest;
import ru.rabtra.devlogcommon.dto.response.UserResponse;
import ru.rabtra.devlogcommon.model.User;

@Component
public class UserMapper {

    public UserResponse toResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .telegramId(user.getTelegramId())
                .telegramChatId(user.getTelegramChatId())
                .build();
    }

    public User toEntity(UserRequest userRequest) {
        return User.builder()
                .telegramId(userRequest.getTelegramId())
                .name(userRequest.getName())
                .telegramChatId(userRequest.getTelegramChatId())
                .build();
    }

}

package ru.rabtra.devlogtelegram.handler.callback;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import ru.rabtra.devlogtelegram.client.UserApiClient;
import ru.rabtra.devlogtelegram.enums.BotStatesEnum;
import ru.rabtra.devlogtelegram.service.BotStateService;
import ru.rabtra.devlogtelegram.util.MessageSender;
import ru.rabtra.devlogtelegram.util.ParseUtils;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Slf4j
public class CreateProjectHandler implements CallbackHandler {

    private final UserApiClient userApiClient;
    private final BotStateService botStateService;
    private final MessageSender messageSender;
    private final ParseUtils parseUtils;

    @Override
    public void handle(CallbackQuery callback) {
        Long chatId = callback.getMessage().getChatId();
        String data = callback.getData();

        Optional<Long> optUserId = parseUtils.parseId(data, chatId);
        if (optUserId.isEmpty()) {
            log.error("Failed to get a user id for chat {}", chatId);
            messageSender.sendMessage(chatId, "Ошибка данных. Не получилось найти пользователя. Попробуйте снова...");
            return;
        }
        Long userId = optUserId.get();

        userApiClient.findByUserId(userId)
                .ifPresentOrElse(
                        user -> userExists(chatId, user.getName()),
                        () -> userNotExists(chatId, userId)
                );
    }

    private void userExists(Long chatId, String username) {
        botStateService.setTempData(chatId, "name", username, 5);
        botStateService.setState(chatId, BotStatesEnum.WAITING_FOR_PROJECT_NAME);
        messageSender.sendMessage(chatId, "Введите имя проекта");

    }

    private void userNotExists(Long chatId, Long userId) {
        log.warn("Failed to find user with id {} for chat {} while creating a project", userId, chatId);
        messageSender.sendMessage(chatId, "Не получилось найти пользователя. Попробуйте еще раз...");
    }
}

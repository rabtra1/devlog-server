package ru.rabtra.devlogtelegram.handler.callback;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import ru.rabtra.devlogcommon.dto.response.UserResponse;
import ru.rabtra.devlogtelegram.client.ProjectApiClient;
import ru.rabtra.devlogtelegram.client.UserApiClient;
import ru.rabtra.devlogtelegram.service.BotStateService;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Slf4j
public class MemberCallbackHandler implements CallbackHandler {

    private final ProjectApiClient projectApiClient;
    private final UserApiClient userApiClient;
    private final TelegramClient telegramClient;
    private final BotStateService botStateService;

    @SneakyThrows
    @Override
    public void handle(CallbackQuery callback) {
        long chatId = callback.getMessage().getChatId();
        String data = callback.getData();
        long projectId = Long.parseLong(botStateService.getTempData(chatId, "projectId"));
        long userId;
        try {
            userId = Long.parseLong(data.substring(data.indexOf(":") + 1));
        } catch (NumberFormatException e) {
            log.error("Could not parse userId[MemberCallbackHandler]: {}", data);
            return;
        }

        Optional<UserResponse> user = userApiClient.findByUserId(userId);
        if (user.isEmpty()) {
            telegramClient.execute(
                    SendMessage.builder()
                            .chatId(chatId)
                            .text("Этот пользователь не учатсник проекта!")
                            .build()
            );
            return;
        }
        Long devChatId = user.get().getTelegramChatId();

        boolean isKicked = projectApiClient.kickDeveloper(projectId, userId);
        if (!isKicked) {
            telegramClient.execute(
                    SendMessage.builder()
                            .chatId(chatId)
                            .text("Не удалось выгнать разработчика!")
                            .build()
            );
            return;
        }

        telegramClient.execute(
                SendMessage.builder()
                        .chatId(chatId)
                        .text("Пользователь выгнан успешно!")
                        .build()
        );

        telegramClient.execute(
                SendMessage.builder()
                        .chatId(devChatId)
                        .text("Вас выгнали из проекта!")
                        .build()
        );
    }
}

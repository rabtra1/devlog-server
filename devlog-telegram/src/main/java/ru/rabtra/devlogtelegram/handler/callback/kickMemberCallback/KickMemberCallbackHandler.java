package ru.rabtra.devlogtelegram.handler.callback.kickMemberCallback;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import ru.rabtra.devlogtelegram.client.ProjectApiClient;
import ru.rabtra.devlogtelegram.handler.callback.CallbackHandler;
import ru.rabtra.devlogtelegram.service.BotStateService;
import ru.rabtra.devlogtelegram.util.MessageSender;
import ru.rabtra.devlogtelegram.util.ParseUtils;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Slf4j
public class KickMemberCallbackHandler implements CallbackHandler {

    private final ProjectApiClient projectApiClient;
    private final BotStateService botStateService;
    private final ParseUtils parseUtils;
    private final MessageSender messageSender;

    @Override
    public void handle(CallbackQuery callback) {
        Long chatId = callback.getMessage().getChatId();
        String data = callback.getData();

        Optional<Long> optUserId = parseUtils.parseId(data, chatId);
        Optional<Long> optProjectId = parseUtils.parseLong(botStateService.getTempData(chatId, "projectId"), chatId);
        Optional<Long> optDevTelegramChatId = parseUtils.parseLong(
                botStateService.getTempData(chatId, "devTelegramChatId"),
                chatId
        );

        if (optUserId.isEmpty()) return;
        if (optProjectId.isEmpty()) return;
        if (optDevTelegramChatId.isEmpty()) return;
        Long userId = optUserId.get();
        Long projectId = optProjectId.get();
        Long devTelegramChatId = optDevTelegramChatId.get();

        Boolean isKicked = projectApiClient.kickDeveloper(projectId, userId);
        if (Boolean.TRUE.equals(isKicked)) {
            kicked(chatId, devTelegramChatId);
        } else {
            notKicked(chatId, projectId, userId);
        }

        botStateService.deleteTempData(chatId, "devTelegramChatId");
    }

    private void kicked(Long chatId, Long devChatId) {
        messageSender.sendMessage(chatId, "Пользователь выгнан успешно!");
        messageSender.sendMessage(devChatId, "Вас выгнали из проекта!");

    }

    private void notKicked(Long chatId, Long projectId, Long userId) {
        log.warn("Failed to kick user {} from project {}", userId, projectId);
        messageSender.sendMessage(chatId, "Этот пользователь не участник проекта!");
    }
}

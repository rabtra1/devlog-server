package ru.rabtra.devlogtelegram.handler.callback;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.apache.coyote.BadRequestException;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import ru.rabtra.devlogcommon.dto.response.UserResponse;
import ru.rabtra.devlogtelegram.client.UserApiClient;
import ru.rabtra.devlogtelegram.enums.BotStatesEnum;
import ru.rabtra.devlogtelegram.handler.command.LeadRoleHandler;
import ru.rabtra.devlogtelegram.service.BotStateService;

@Component
@RequiredArgsConstructor
public class CreateProjectHandler implements CallbackHandler {

    private final UserApiClient userApiClient;
    private final BotStateService botStateService;
    private final TelegramClient telegramClient;

    @Override
    @SneakyThrows
    public void handle(CallbackQuery callback) {
        UserResponse user = userApiClient.findByTelegramId(callback.getFrom().getId())
                .orElseThrow(() -> new EntityNotFoundException("User not found."));
        Long chatId = callback.getMessage().getChatId();
        botStateService.setTempData(chatId, "name", user.getName(), 5);
        botStateService.setState(chatId, BotStatesEnum.WAITING_FOR_PROJECT_NAME);
        telegramClient.execute(
                SendMessage.builder()
                        .chatId(chatId)
                        .text("Введите имя проекта")
                        .build()
        );
    }
}

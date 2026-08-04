package ru.rabtra.devlogtelegram.handler.state;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import ru.rabtra.devlogcommon.dto.response.ProjectResponse;
import ru.rabtra.devlogcommon.dto.response.UserResponse;
import ru.rabtra.devlogtelegram.client.ProjectApiClient;
import ru.rabtra.devlogtelegram.client.UserApiClient;
import ru.rabtra.devlogtelegram.enums.BotStatesEnum;
import ru.rabtra.devlogtelegram.service.BotStateService;
import ru.rabtra.devlogtelegram.util.KeyboardUtils;
import ru.rabtra.devlogtelegram.util.MessageSender;

import java.text.MessageFormat;
import java.util.List;
import java.util.Optional;

@Component
@Slf4j
@RequiredArgsConstructor
public class WaitingTokenHandler implements StateHandler {

    private final BotStateService botStateService;
    private final MessageSender messageSender;
    private final UserApiClient userApiClient;
    private final ProjectApiClient projectApiClient;


    @Override
    public void handle(Message message) {
        Long chatId = message.getChatId();
        String token = message.getText();
        if (token == null || token.isBlank()) {
            messageSender.sendMessage(chatId, "Невалидный токен. Уточните правильный токен у тимлида.");
            return;
        }
        Optional<Long> optTeamleadChatId = userApiClient.getTeamleadChatId(token);
        Optional<ProjectResponse> optProject = projectApiClient.findByToken(token);
        Optional<UserResponse> optDev = userApiClient.findByTelegramId(message.getFrom().getId());
        if (optTeamleadChatId.isEmpty()) {
            log.warn("Failed to find a teamlead for project with token: {}", token);
            messageSender.sendMessage(chatId, "Тимлид проекта не был найден. Попробуйте позже.");
            return;
        }
        if (optProject.isEmpty()) {
            log.warn("Failed to find a project by token: {}", token);
            messageSender.sendMessage(chatId,
                    "Не получилось найти проект по данному токену. Уточните токен у вашего тимлида.");
            return;
        }
        if (optDev.isEmpty()) {
            log.error("Failed to get developer entity in chat {}. | optDev | is empty", chatId);
            messageSender.sendMessage(chatId, "Ошибка данных. Попробуйте снова.");
            return;
        }

        long devId = optDev.get().getId();
        long teamleadChatId = optTeamleadChatId.get();
        ProjectResponse project = optProject.get();

        UserResponse dev = optDev.get();

        List<InlineKeyboardButton> buttons = List.of(
                InlineKeyboardButton.builder()
                        .text("Принять")
                        .callbackData("accept_member:" + devId + ":" + chatId + ":" + project.getId())
                        .build(),
                InlineKeyboardButton.builder()
                        .text("Отклонить")
                        .callbackData("reject_member:" + chatId)
                        .build()
        );

        InlineKeyboardMarkup keyboard = KeyboardUtils.createKeyboard(buttons, 2);
        String messageToSend = MessageFormat.format(
                "В проект {0} хочет вступить {1}",
                project.getName(),
                dev.getName()
        );
        messageSender.sendMessage(teamleadChatId, messageToSend, keyboard);
        messageSender.sendMessage(chatId, "Запрос отправлен. Ожидайте ответа.");
        botStateService.setState(chatId, BotStatesEnum.DEFAULT);
    }
}

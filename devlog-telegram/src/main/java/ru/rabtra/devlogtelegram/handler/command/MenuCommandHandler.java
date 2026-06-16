package ru.rabtra.devlogtelegram.handler.command;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import ru.rabtra.devlogcommon.model.Role;
import ru.rabtra.devlogtelegram.client.ProjectApiClient;
import ru.rabtra.devlogtelegram.service.BotStateService;

import java.util.List;

@Component
@RequiredArgsConstructor
public class MenuCommandHandler implements CommandHandler {

    private final TelegramClient telegramClient;
    private final BotStateService botStateService;
    private final ProjectApiClient projectApiClient;

    @SneakyThrows
    @Override
    public void handle(Message message) {
        Long projectId = Long.parseLong(botStateService.getTempData(message.getChatId(), "currProjectId"));
        Role role = projectApiClient.getRole(message.getFrom().getId(), projectId);
        ReplyKeyboardMarkup keyboard = null;
        if (role == Role.TEAMLEAD) {
            keyboard = ReplyKeyboardMarkup.builder()
                    .keyboardRow(
                            new KeyboardRow(List.of(
                                    KeyboardButton.builder().text("Отчеты").build(),
                                    KeyboardButton.builder().text("Участники").build(),
                                    KeyboardButton.builder().text("Проекты").build()
                            ))
                    )
                    .resizeKeyboard(true)
                    .build();
        } else {
            keyboard = ReplyKeyboardMarkup.builder()
                    .keyboardRow(
                            new KeyboardRow(List.of(
                                    KeyboardButton.builder().text("Мои отчеты").build(),
                                    KeyboardButton.builder().text("Участники").build(),
                                    KeyboardButton.builder().text("Проекты").build()
                            ))
                    )
                    .resizeKeyboard(true)
                    .build();
        }
        telegramClient.execute(
                SendMessage.builder()
                        .text("Что бы вы хотели сделать/посмотреть?")
                        .replyMarkup(keyboard)
                        .chatId(message.getChatId())
                        .build()
        );
    }

}

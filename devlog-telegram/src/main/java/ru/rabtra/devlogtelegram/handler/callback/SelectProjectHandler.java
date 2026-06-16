package ru.rabtra.devlogtelegram.handler.callback;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import ru.rabtra.devlogcommon.dto.response.ProjectResponse;
import ru.rabtra.devlogtelegram.client.ProjectApiClient;
import ru.rabtra.devlogtelegram.service.BotStateService;

import java.util.List;

@Component
@RequiredArgsConstructor
public class SelectProjectHandler implements CallbackHandler {

    private final ProjectApiClient projectApiClient;
    private final BotStateService botStateService;
    private final TelegramClient telegramClient;

    @Override
    public void handle(CallbackQuery callback) {
        String data = callback.getData();
        Long projectId;
        try {
            projectId = Long.parseLong(data.substring(data.indexOf(":") + 1));
        } catch (NumberFormatException e) {
            System.err.println("Could not parse projectId[SelectProjectHandler]: " + data);
            return;
        }

        ProjectResponse project = projectApiClient.getProject(projectId)
                .orElseThrow(() -> new EntityNotFoundException("Project not found"));
        Long chatId = callback.getMessage().getChatId();
        botStateService.setTempData(chatId, "projectId", String.valueOf(projectId));
        botStateService.setTempData(chatId, "projectToken", project.getToken());
        System.out.println("token: " + project.getToken());
        ReplyKeyboardMarkup keyboard = ReplyKeyboardMarkup.builder()
                .keyboardRow(
                        new KeyboardRow(List.of(
                                KeyboardButton.builder()
                                        .text("Отчеты")
                                        .build(),
                                KeyboardButton.builder()
                                        .text("Участники")
                                        .build(),
                                KeyboardButton.builder()
                                        .text("Уникальный токен")
                                        .style("success")
                                        .build(),
                                KeyboardButton.builder()
                                        .text("Назад к выбору проекта")
                                        .build()
                        ))
                )
                .resizeKeyboard(true)
                .build();

        try {
            telegramClient.execute(
                    SendMessage.builder()
                            .text("Выберите действие")
                            .chatId(chatId)
                            .replyMarkup(keyboard)
                            .build()
            );
        } catch (TelegramApiException e) {
            System.err.println("Could not send message[SelectProjectHandler]: " + e.getMessage());
        }
    }
}

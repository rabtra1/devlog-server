package ru.rabtra.devlogtelegram.handler.callback;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;
import ru.rabtra.devlogcommon.dto.response.ProjectResponse;
import ru.rabtra.devlogtelegram.client.ProjectApiClient;
import ru.rabtra.devlogtelegram.service.BotStateService;
import ru.rabtra.devlogtelegram.util.MessageSender;
import ru.rabtra.devlogtelegram.util.ParseUtils;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Slf4j
public class SelectProjectHandler implements CallbackHandler {

    private final ProjectApiClient projectApiClient;
    private final BotStateService botStateService;
    private final MessageSender messageSender;
    private final ParseUtils parseUtils;

    @Override
    public void handle(CallbackQuery callback) {
        Long chatId = callback.getMessage().getChatId();
        String data = callback.getData();

        Optional<Long> optProjectId = parseUtils.parseId(data, chatId);
        if (optProjectId.isEmpty()) {
            log.error("Failed to get a project id for chat {}", chatId);
            messageSender.sendMessage(chatId, "Ошибка данных. Не получилось найти проект. Попробуйте снова...");
            return;
        }
        Long projectId = optProjectId.get();

        projectApiClient.getProject(projectId)
                .ifPresentOrElse(
                        project -> projectExists(chatId, project),
                        () -> projectNotExists(chatId)
                );
    }

    private void projectExists(Long chatId, ProjectResponse project) {
        botStateService.setTempData(chatId, "projectId", String.valueOf(project.getId()));
        botStateService.setTempData(chatId, "projectToken", project.getToken());
        List<KeyboardButton> buttons = List.of(
                new KeyboardButton("Отчеты"),
                new KeyboardButton("Участники"),
                KeyboardButton.builder()
                        .text("Уникальный токен")
                        .style("success")
                        .build(),
                new KeyboardButton("Назад к выбору проекта")
        );
        ReplyKeyboardMarkup keyboard = ReplyKeyboardMarkup.builder()
                .keyboardRow(new KeyboardRow(buttons))
                .resizeKeyboard(true)
                .build();

        messageSender.sendMessage(chatId, "Выберите действие", keyboard);
    }

    private void projectNotExists(Long chatId) {
        messageSender.sendMessage(chatId, "Проект не найден. Попробуйте снова введя команду /start");
    }
}

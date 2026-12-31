package ru.rabtra.devlogtelegram.handler.command;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardRow;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;
import ru.rabtra.devlogcommon.dto.UserProjectDto;
import ru.rabtra.devlogtelegram.client.UserApiClient;
import ru.rabtra.devlogtelegram.service.BotStateService;
import ru.rabtra.devlogtelegram.util.KeyboardUtils;
import ru.rabtra.devlogtelegram.util.MessageSender;

import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class StartCommandHandler implements CommandHandler {

    private final UserApiClient userApiClient;
    private final MessageSender messageSender;
    private static final int BUTTONS_PER_ROW = 3;
    private final BotStateService botStateService;

    @Override
    public void handle(Message message) {
        Long telegramId = message.getFrom().getId();
        Long chatId = message.getChatId();
        userApiClient.findByTelegramId(telegramId)
                .ifPresentOrElse(
                        user -> userExists(chatId, user.getId()),
                        () -> userNotExists(chatId)
                );
    }

    private void userExists(Long chatId, Long userId) {
        if (userApiClient.checkIfUserIsDeveloper(userId)) {
            ReplyKeyboardMarkup keyboard = ReplyKeyboardMarkup.builder()
                    .keyboardRow(
                            new KeyboardRow(List.of(
                                    KeyboardButton.builder().text("Вступить в проект").build()
                            ))
                    )
                    .resizeKeyboard(true)
                    .build();
            messageSender.sendMessage(chatId, "Выберите действие", keyboard);
            return;
        }
        List<UserProjectDto> userProjects = userApiClient.getUserProjects(userId);
        List<InlineKeyboardButton> keyboardButtons = userProjects.stream()
                .map(p -> InlineKeyboardButton.builder()
                        .text(p.getProjectName())
                        .callbackData("select_project:" + p.getProjectId())
                        .build()
                )
                .collect(Collectors.toList());
        InlineKeyboardMarkup keyboardMarkup = KeyboardUtils.createKeyboard(keyboardButtons, BUTTONS_PER_ROW);
        InlineKeyboardRow createRow = new InlineKeyboardRow();
        createRow.add(
                InlineKeyboardButton.builder()
                        .text("Создать проект")
                        .callbackData("create_project:" + userId)
                        .build()
        );
        keyboardMarkup.getKeyboard().add(createRow);
        messageSender.sendMessage(chatId, "Ваши проекты", keyboardMarkup);
    }

    private void userNotExists(Long chatId) {
        ReplyKeyboardMarkup keyboard = ReplyKeyboardMarkup.builder()
                .keyboardRow(
                        new KeyboardRow(List.of(
                                KeyboardButton.builder().text("Я тимлид").build(),
                                KeyboardButton.builder().text("Я разработчик").build()
                        ))
                )
                .resizeKeyboard(true)
                .build();
        messageSender.sendMessage(chatId, "Привет! Кто ты?", keyboard);
    }
}

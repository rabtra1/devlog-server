package ru.rabtra.devlogtelegram.handler.command;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardRow;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import ru.rabtra.devlogcommon.dto.UserProjectDto;
import ru.rabtra.devlogcommon.dto.response.UserResponse;
import ru.rabtra.devlogtelegram.client.UserApiClient;
import ru.rabtra.devlogtelegram.config.BotProperties;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class StartCommandHandler implements CommandHandler {

    private final TelegramClient client;
    private final UserApiClient userApiClient;

    @SneakyThrows
    @Override
    public void handle(Message message) {
        Long telegramId = message.getFrom().getId();
        Optional<UserResponse> user = userApiClient.findByTelegramId(telegramId);
        if (user.isPresent()) {
            List<UserProjectDto> userProjects = userApiClient.getUserProjects(user.get().getId());
            List<InlineKeyboardRow> rows = new ArrayList<>();
            InlineKeyboardRow row = new InlineKeyboardRow();
            int counter = 0;
            for (var p : userProjects) {
                InlineKeyboardButton button = InlineKeyboardButton.builder()
                        .text(p.getProjectName())
                        .callbackData("select_project:" + p.getProjectId())
                        .build();
                row.add(button);
                if (++counter == 3) {
                    rows.add(row);
                    counter = 0;
                    row = new InlineKeyboardRow();
                }
            }
            if (!row.isEmpty()) {
                rows.add(row);
            }

            InlineKeyboardRow createRow = new InlineKeyboardRow();
            createRow.add(
                    InlineKeyboardButton.builder()
                            .text("Создать проект")
                            .callbackData("create_project")
                            .build()
            );
            rows.add(createRow);
            client.execute(SendMessage.builder()
                    .chatId(message.getChatId())
                    .text("Ваши проекты:")
                    .replyMarkup(InlineKeyboardMarkup.builder().keyboard(rows).build())
                    .build());
            return;
        }
        ReplyKeyboardMarkup keyboard = ReplyKeyboardMarkup.builder()
                .keyboardRow(
                        new KeyboardRow(List.of(
                                KeyboardButton.builder().text("Я тимлид").build(),
                                KeyboardButton.builder().text("Я разработчик").build()
                        ))
                )
                .resizeKeyboard(true)
                .build();
        client.execute(
                SendMessage.builder()
                        .text("Привет! Кто ты?")
                        .chatId(message.getChatId())
                        .replyMarkup(keyboard)
                        .build()
        );
    }
    
}

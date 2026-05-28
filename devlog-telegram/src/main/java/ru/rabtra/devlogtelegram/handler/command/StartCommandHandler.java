package ru.rabtra.devlogtelegram.handler.command;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import ru.rabtra.devlogtelegram.client.UserApiClient;
import ru.rabtra.devlogtelegram.config.BotProperties;

import java.util.List;

@Component
@RequiredArgsConstructor
public class StartCommandHandler implements CommandHandler {

    private final TelegramClient client;
    private final UserApiClient userApiClient;

    @SneakyThrows
    @Override
    public void handle(Message message) {
        if (userApiClient.findByTelegramId(message.getFrom().getId()).isPresent()) {
            ReplyKeyboardMarkup keyboard = ReplyKeyboardMarkup.builder()
                    .keyboardRow(
                            new KeyboardRow(List.of(
                                    KeyboardButton.builder().text("Главное меню").build()
                            ))
                    )
                    .resizeKeyboard(true)
                    .build();
            client.execute(
                    SendMessage.builder()
                            .text("Добро пожаловать.")
                            .chatId(message.getChatId())
                            .replyMarkup(keyboard)
                            .build()
            );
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

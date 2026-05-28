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

import java.util.List;

@Component
@RequiredArgsConstructor
public class MenuCommandHandler implements CommandHandler {

    private final TelegramClient telegramClient;

    @SneakyThrows
    @Override
    public void handle(Message message) {
        ReplyKeyboardMarkup keyboard = ReplyKeyboardMarkup.builder()
                .keyboardRow(
                        new KeyboardRow(List.of(
                                KeyboardButton.builder().text("Отчеты").build(),
                                KeyboardButton.builder().text("Участники").build(),
                                KeyboardButton.builder().text("Проекты").build()
                        ))
                )
                .resizeKeyboard(true)
                .build();
        telegramClient.execute(
                SendMessage.builder()
                        .text("Что бы вы хотели сделать/посмотреть?")
                        .replyMarkup(keyboard)
                        .chatId(message.getChatId())
                        .build()
        );
    }

}

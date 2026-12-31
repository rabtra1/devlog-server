package ru.rabtra.devlogtelegram.util;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboard;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

@Component
@RequiredArgsConstructor
@Slf4j
public final class MessageSender {
    private final TelegramClient client;

    public void sendMessage(Long chatId, String message) {
        try {
            client.execute(
                    SendMessage.builder()
                            .chatId(chatId)
                            .text(message)
                            .build()
            );
        } catch (TelegramApiException e) {
            log.error("Could not send a message: {}", e.getMessage());
        }
    }

    public void sendMessage(Long chatId, String message, ReplyKeyboard keyboard) {
        try {
            client.execute(
                    SendMessage.builder()
                            .chatId(chatId)
                            .text(message)
                            .replyMarkup(keyboard)
                            .build()
            );
        } catch (TelegramApiException ex) {
            log.error("Could not send a message with keyboard: {}", ex.getMessage());
        }
    }
}

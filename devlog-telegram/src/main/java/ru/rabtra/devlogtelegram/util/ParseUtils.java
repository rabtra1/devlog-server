package ru.rabtra.devlogtelegram.util;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Slf4j
public class ParseUtils {

    private final MessageSender messageSender;

    public Optional<Long> parseId(String data, Long chatId) {
        return parseId(data, chatId, "Ошибка данных. Попробуйте снова.");
    }

    public Optional<Long> parseId(String data, Long chatId, String errorMessage) {
        if (data == null || !data.contains(":")) {
            log.warn("Invalid callback data format for chat {}: {}", chatId, data);
            messageSender.sendMessage(chatId, errorMessage);
            return Optional.empty();
        }
        return parseLong(data.substring(data.indexOf(':') + 1), chatId, errorMessage);
    }

    public Optional<Long> parseLong(String data, Long chatId) {
        return parseLong(data, chatId, "Ошибка данных. Попробуйте снова.");
    }

    public Optional<Long> parseLong(String data, Long chatId, String errorMessage) {
        try {
            return Optional.of(Long.parseLong(data));
        } catch (NumberFormatException | NullPointerException ex) {
            log.error("Failed to parse Long '{}' for chat {}: {}", data, chatId, ex.getMessage());
            messageSender.sendMessage(chatId, errorMessage);
            return Optional.empty();
        }
    }
}
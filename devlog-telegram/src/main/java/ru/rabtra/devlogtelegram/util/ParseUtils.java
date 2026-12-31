package ru.rabtra.devlogtelegram.util;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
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

    public List<Optional<Long>> parseThreeIds(String data, Long chatId) {
        return parseThreeIds(data, chatId, "Ошибка данных. Попробуйте снова.");
    }

    public List<Optional<Long>> parseThreeIds(String data, Long chatId, String errorMessage) {
        if (data == null || !data.contains(":")) {
            log.warn("Invalid callback data format for chat {}: {}", chatId, data);
            messageSender.sendMessage(chatId, errorMessage);
            return List.of(Optional.empty(), Optional.empty(), Optional.empty());
        }

        String[] parts = data.split(":");

        if (parts.length != 4) {
            log.warn("Expected 4 parts in callback data for chat {}. Received: {}", chatId, data);
            messageSender.sendMessage(chatId, errorMessage);
            return List.of(Optional.empty(), Optional.empty(), Optional.empty());
        }

        Optional<Long> firstId = parseLong(parts[1], chatId, errorMessage);

        Optional<Long> secondId = firstId.isPresent()
                ? parseLong(parts[2], chatId, errorMessage)
                : Optional.empty();

        Optional<Long> thirdId = secondId.isPresent()
                ? parseLong(parts[3], chatId, errorMessage)
                : Optional.empty();

        return List.of(firstId, secondId, thirdId);
    }
}
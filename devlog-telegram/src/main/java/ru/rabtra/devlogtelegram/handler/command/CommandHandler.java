package ru.rabtra.devlogtelegram.handler.command;

import org.telegram.telegrambots.meta.api.objects.message.Message;

public interface CommandHandler {
    void handle(Message message);
}

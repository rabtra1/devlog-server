package ru.rabtra.devlogtelegram.handler.state;

import org.telegram.telegrambots.meta.api.objects.message.Message;

public interface StateHandler {
    void handle(Message message);
}

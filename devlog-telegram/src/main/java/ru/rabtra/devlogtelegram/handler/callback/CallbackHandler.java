package ru.rabtra.devlogtelegram.handler.callback;

import org.telegram.telegrambots.meta.api.objects.CallbackQuery;

public interface CallbackHandler {
    void handle(CallbackQuery callback);
}

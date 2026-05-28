package ru.rabtra.devlogtelegram.bot;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;

import java.util.Map;

import org.springframework.stereotype.Component;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import ru.rabtra.devlogtelegram.config.BotProperties;
import ru.rabtra.devlogtelegram.enums.BotStatesEnum;
import ru.rabtra.devlogtelegram.handler.callback.CallbackHandler;
import ru.rabtra.devlogtelegram.handler.command.CommandHandler;
import ru.rabtra.devlogtelegram.handler.state.StateHandler;
import ru.rabtra.devlogtelegram.service.BotStateService;

@Component
@RequiredArgsConstructor
public class UpdateRouter implements LongPollingSingleThreadUpdateConsumer {
    
    private final Map<String, CommandHandler> commandHandlers;
    private final Map<BotStatesEnum, StateHandler> stateHandlers;
    private final Map<String, CallbackHandler> callbackHandlers;
    private final BotStateService stateService;

    @Override
    public void consume(Update update) {
        if (update.hasMessage() && update.getMessage().hasText()) {
            processMessage(update.getMessage());
        } else if (update.hasCallbackQuery()) {
            processCallback(update.getCallbackQuery());
        }
    }

    private void processMessage(Message message) {
        String text = message.getText();
        Long chatId = message.getChatId();

        if (commandHandlers.containsKey(text)) {
            commandHandlers.get(text).handle(message);
            return;
        }

        BotStatesEnum state = stateService.getState(chatId);
        if (stateHandlers.containsKey(state)) {
            stateHandlers.get(state).handle(message);
        }
    }

    private void processCallback(CallbackQuery callback) {
        String data = callback.getData();
        callbackHandlers.entrySet().stream()
                .filter(e -> data.startsWith(e.getKey()))
                .findFirst()
                .ifPresent(e -> e.getValue().handle(callback));
    }
}

package ru.rabtra.devlogtelegram.bot;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import ru.rabtra.devlogtelegram.enums.BotStatesEnum;
import ru.rabtra.devlogtelegram.handler.callback.CallbackHandler;
import ru.rabtra.devlogtelegram.handler.command.CommandHandler;
import ru.rabtra.devlogtelegram.handler.state.StateHandler;
import ru.rabtra.devlogtelegram.service.BotStateService;

import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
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
        if (data == null || data.isBlank()) {
            log.warn("Empty callback data");
            return;
        }
        String callbackName = data.contains(":") ? data.substring(0, data.indexOf(':')) : data;
        CallbackHandler callbackHandler = callbackHandlers.get(callbackName);
        if (callbackHandler == null) {
            log.warn("No handler found for callback {}", data);
            return;
        }
        callbackHandler.handle(callback);
    }
}

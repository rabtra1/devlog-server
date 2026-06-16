package ru.rabtra.devlogtelegram.handler.state;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import ru.rabtra.devlogtelegram.config.BotProperties;
import ru.rabtra.devlogtelegram.enums.BotStatesEnum;
import ru.rabtra.devlogtelegram.service.BotStateService;

@Component
@RequiredArgsConstructor
public class WaitingNameLeadHandler implements StateHandler {

    private final BotStateService botStateService;
    private final TelegramClient telegramClient;

    @SneakyThrows
    @Override
    public void handle(Message message) {
        Long chatId = message.getChatId();
        botStateService.setTempData(chatId, "name", message.getText(), 5);
        botStateService.setState(chatId, BotStatesEnum.WAITING_FOR_PROJECT_NAME);
        telegramClient.execute(
                SendMessage.builder()
                        .chatId(chatId)
                        .text("Введите имя проекта")
                        .build()
        );
    }
    
}

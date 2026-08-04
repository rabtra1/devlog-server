package ru.rabtra.devlogtelegram.handler.state;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import ru.rabtra.devlogtelegram.client.UserApiClient;
import ru.rabtra.devlogtelegram.enums.BotStatesEnum;
import ru.rabtra.devlogtelegram.service.BotStateService;
import ru.rabtra.devlogtelegram.util.MessageSender;

@Component
@RequiredArgsConstructor
public class WaitingNameLeadHandler implements StateHandler {

    private final BotStateService botStateService;
    private final MessageSender messageSender;
    private final UserApiClient userApiClient;

    @Override
    public void handle(Message message) {
        Long chatId = message.getChatId();
        Long telegramId = message.getFrom().getId();
        if (userApiClient.findByTelegramId(telegramId).isPresent()) {
            messageSender.sendMessage(chatId, "Такой пользователь уже существует.");
            return;
        }
        botStateService.setTempData(chatId, "name", message.getText(), 5);
        botStateService.setState(chatId, BotStatesEnum.WAITING_FOR_PROJECT_NAME);
        messageSender.sendMessage(chatId, "Введите имя проекта");
    }
    
}

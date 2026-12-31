package ru.rabtra.devlogtelegram.handler.command;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import ru.rabtra.devlogtelegram.enums.BotStatesEnum;
import ru.rabtra.devlogtelegram.service.BotStateService;
import ru.rabtra.devlogtelegram.util.MessageSender;

@Component
@RequiredArgsConstructor
public class JoinProjectCommandHandler implements CommandHandler {
    private final BotStateService botStateService;
    private final MessageSender messageSender;

    @Override
    public void handle(Message message) {
        Long chatId = message.getChatId();
        botStateService.setState(chatId, BotStatesEnum.WAITING_FOR_PROJECT_TOKEN);
        messageSender.sendMessage(chatId, "Введите токен проекта");
    }
}

package ru.rabtra.devlogtelegram.handler.command;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import ru.rabtra.devlogtelegram.service.BotStateService;

@Component
@RequiredArgsConstructor
public class ProjectTokenHandler implements CommandHandler {

    private final BotStateService botStateService;
    private final TelegramClient telegramClient;

    @Override
    public void handle(Message message) {
        try {
            Long chatId = message.getChatId();
            telegramClient.execute(
                    SendMessage.builder()
                            .text(botStateService.getTempData(chatId, "projectToken"))
                            .chatId(chatId)
                            .build()
            );

            botStateService.deleteTempData(chatId, "projectToken");
        } catch (TelegramApiException e) {
            System.err.println("Could not send message: " + e.getMessage());
        }
    }
}

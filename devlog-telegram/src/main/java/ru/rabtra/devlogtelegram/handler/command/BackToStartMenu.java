package ru.rabtra.devlogtelegram.handler.command;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.message.Message;

@Component
@RequiredArgsConstructor
public class BackToStartMenu implements CommandHandler {
    private final StartCommandHandler startCommandHandler;

    @Override
    public void handle(Message message) {
        startCommandHandler.handle(message);
    }

}

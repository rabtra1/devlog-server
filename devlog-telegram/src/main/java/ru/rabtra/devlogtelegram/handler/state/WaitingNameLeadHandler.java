package ru.rabtra.devlogtelegram.handler.state;

import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.message.Message;

@Component
public class WaitingNameLeadHandler implements StateHandler {

    @Override
    public void handle(Message message) {
    }
    
}

package ru.rabtra.devlogtelegram.handler.callback;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import ru.rabtra.devlogtelegram.util.MessageSender;
import ru.rabtra.devlogtelegram.util.ParseUtils;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Slf4j
public class RejectMemberHandler implements CallbackHandler {

    private final ParseUtils parseUtils;
    private final MessageSender messageSender;

    @Override
    public void handle(CallbackQuery callback) {
        Long chatId = callback.getMessage().getChatId();
        String data = callback.getData();

        Optional<Long> optDevChatId = parseUtils.parseId(data, chatId);
        if (optDevChatId.isEmpty()) {
            return;
        }

        long devChatId = optDevChatId.get();

        messageSender.sendMessage(chatId, "Запрос на вступление отклонен.");
        messageSender.sendMessage(devChatId, "Тимлид отклонил запрос на вступление.");
    }
    
}

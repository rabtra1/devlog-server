package ru.rabtra.devlogtelegram.handler.callback.kickMemberCallback;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import ru.rabtra.devlogtelegram.handler.callback.CallbackHandler;
import ru.rabtra.devlogtelegram.handler.command.ProjectMembersHandler;

@Component
@RequiredArgsConstructor
@Slf4j
public class BackToMembersCallbackHandler implements CallbackHandler {

    private final ProjectMembersHandler projectMembersHandler;

    @Override
    public void handle(CallbackQuery callback) {
        if (callback.getMessage() instanceof Message message) {
            projectMembersHandler.handle(message);
        } else {
            log.warn("Callback message is not accessible for chat {}", callback.getMessage().getChatId());
        }
    }
}

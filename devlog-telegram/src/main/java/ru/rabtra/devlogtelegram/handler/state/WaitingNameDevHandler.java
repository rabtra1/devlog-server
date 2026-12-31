package ru.rabtra.devlogtelegram.handler.state;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import ru.rabtra.devlogcommon.dto.request.UserRequest;
import ru.rabtra.devlogtelegram.client.UserApiClient;
import ru.rabtra.devlogtelegram.enums.BotStatesEnum;
import ru.rabtra.devlogtelegram.service.BotStateService;
import ru.rabtra.devlogtelegram.util.MessageSender;

@Component
@Slf4j
@RequiredArgsConstructor
public class WaitingNameDevHandler implements StateHandler {

    private final BotStateService botStateService;
    private final MessageSender messageSender;
    private final UserApiClient userApiClient;

    @Override
    public void handle(Message message) {
        Long chatId = message.getChatId();
        Long telegramId = message.getFrom().getId();
        String name = message.getText();
        if (name == null || name.isBlank()) {
            log.warn("Got null or blank name for developer chat {}", chatId);
            messageSender.sendMessage(chatId, "Невалидное имя. Попробуйте снова.");
            return;
        }

        UserRequest userRequest = UserRequest.builder()
                .telegramChatId(chatId)
                .telegramId(telegramId)
                .name(name)
                .build();

        try {
            userApiClient.save(userRequest);
            messageSender.sendMessage(chatId, "Добро пожаловать в систему DevLog!");
        } catch (HttpClientErrorException.Conflict conflict) {
            log.warn("Failed to save user: {}. CONFLICT", userRequest);
            messageSender.sendMessage(chatId, "Такой пользователь уже существует");
        } catch (HttpClientErrorException.BadRequest badRequest) {
            log.warn("Failed to save user: {}. BAD_REQUEST", userRequest);
            messageSender.sendMessage(chatId, "Ошибка в данных. Проверьте имя и попробуйте снова.");
        } catch (HttpServerErrorException serverEx) {
            log.error("Failed to save user: {}. SERVER_ERROR", userRequest);
            messageSender.sendMessage(chatId, "Ошибка на сервере. Попробуйте позже.");
        } catch (Exception ex) {
            log.error("Unexcepted error for chat {}", chatId, ex);
            messageSender.sendMessage(chatId, "Произошла техническая ошибка. Попробуйте позже.");
        } finally {
            botStateService.setState(chatId, BotStatesEnum.DEFAULT);
        }
    }
}

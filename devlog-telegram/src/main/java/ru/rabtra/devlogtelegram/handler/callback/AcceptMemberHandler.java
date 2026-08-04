package ru.rabtra.devlogtelegram.handler.callback;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import ru.rabtra.devlogtelegram.client.ProjectApiClient;
import ru.rabtra.devlogtelegram.util.MessageSender;
import ru.rabtra.devlogtelegram.util.ParseUtils;

import java.util.List;
import java.util.Optional;

@Component
@Slf4j
@RequiredArgsConstructor
public class AcceptMemberHandler implements CallbackHandler {

    private final MessageSender messageSender;
    private final ParseUtils parseUtils;
    private final ProjectApiClient projectApiClient;

    @Override
    public void handle(CallbackQuery callback) {
        String data = callback.getData();
        Long chatId = callback.getMessage().getChatId();
        List<Optional<Long>> ids = parseUtils.parseThreeIds(data, chatId);
        boolean allExists = ids.stream().allMatch(Optional::isPresent);
        if (!allExists) {
            log.error("Failed to get data to add developer to the project for chat {}", chatId);
            messageSender.sendMessage(chatId, "Ошибка данных. Скажите разработчику повторить запрос.");
            return;
        }
        Long devId = ids.get(0).get();
        Long devChatId = ids.get(1).get();
        Long projectId = ids.get(2).get();

        try {
            projectApiClient.addDeveloper(devId, projectId);
            messageSender.sendMessage(chatId, "Вы приняли запрос.");
            messageSender.sendMessage(devChatId, "Вас приняли в проект.");
        } catch (HttpClientErrorException.Conflict conflict) {
            log.warn("Failed to add developer with id {} to project with id {} for chat {}. CONFLICT",
                    devId, projectId, chatId, conflict);
            messageSender.sendMessage(chatId, "Ошибка добавления. Такой разработчик уже есть в проекте.");
            messageSender.sendMessage(devChatId, "Вы уже разработчик проекта.");
        } catch (HttpServerErrorException serverEx) {
            log.error("Failed to add developer {} to project {} for chat {}. SERVER_ERROR", devId, projectId, chatId, serverEx);
            messageSender.sendMessage(chatId, "Ошибка на сервере. Попробуйте позже.");
            messageSender.sendMessage(devChatId, "Ошибка на сервере. Попробуйте позже.");
        } catch (Exception ex) {
            log.error("Unexcepted error for chat {}", chatId, ex);
            messageSender.sendMessage(chatId, "Произошла техническая ошибка. Попробуйте позже.");
        }
    }
}

package ru.rabtra.devlogtelegram.handler.state;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import ru.rabtra.devlogcommon.dto.request.CreateProjectRequest;
import ru.rabtra.devlogcommon.dto.request.ProjectRequest;
import ru.rabtra.devlogcommon.dto.request.UserRequest;
import ru.rabtra.devlogtelegram.client.ProjectApiClient;
import ru.rabtra.devlogtelegram.enums.BotStatesEnum;
import ru.rabtra.devlogtelegram.service.BotStateService;
import ru.rabtra.devlogtelegram.util.MessageSender;

@Component
@RequiredArgsConstructor
@Slf4j
public class WaitingProjectNameHandler implements StateHandler {

    private final BotStateService botStateService;
    private final ProjectApiClient projectApiClient;
    private final MessageSender messageSender;

    @Override
    public void handle(Message message) {
        Long chatId = message.getChatId();
        String leadName = botStateService.getTempData(chatId, "name");
        Long leadTelegramId = message.getFrom().getId();
        String projectName = message.getText();
        if (projectName == null || projectName.isBlank()) {
            log.warn("Got projectName null or blank for chat {}", chatId);
            messageSender.sendMessage(chatId, "Имя проекта не может быть пустым");
            return;
        }

        ProjectRequest projectRequest = ProjectRequest.builder()
                .name(projectName)
                .build();
        UserRequest userRequest = UserRequest.builder()
                .telegramId(leadTelegramId)
                .name(leadName)
                .telegramChatId(chatId)
                .build();

        CreateProjectRequest createProjectRequest = new CreateProjectRequest(projectRequest, userRequest);
        try {
            projectApiClient
                    .createProject(createProjectRequest);
        } catch (HttpClientErrorException.Conflict conflict) {
            log.warn("Failed to create a project for chat {}. Request: {}. CONFLICT", chatId, createProjectRequest, conflict);
            messageSender.sendMessage(chatId, "Такой проект уже существует.");
        } catch (HttpClientErrorException.BadRequest badRequest) {
            log.warn("Failed to create project for chat {}. Request: {}. BAD_REQUEST", chatId, createProjectRequest, badRequest);
            messageSender.sendMessage(chatId, "Невалидные данные. Измените их и попробуйте снова.");
        } catch (HttpServerErrorException serverEx) {
            log.error("Failed to create project for chat {}. Request: {}. SERVER_ERROR", chatId, createProjectRequest, serverEx);
            messageSender.sendMessage(chatId, "Ошибка на сервере. Попробуйте позже.");
        } catch(Exception ex) {
            log.error("UNEXPECTED ERROR while creating project for chat {}. Request: {}.", chatId, createProjectRequest, ex);
            messageSender.sendMessage(chatId, "Произошла техническая ошибка. Попробуйте позже.");
        } finally {
            botStateService.setState(chatId, BotStatesEnum.DEFAULT);
            botStateService.deleteTempData(chatId, "name");
        }
    }
}

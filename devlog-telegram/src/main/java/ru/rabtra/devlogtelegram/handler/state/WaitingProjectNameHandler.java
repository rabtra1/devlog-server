package ru.rabtra.devlogtelegram.handler.state;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import ru.rabtra.devlogcommon.dto.request.CreateProjectRequest;
import ru.rabtra.devlogcommon.dto.request.ProjectRequest;
import ru.rabtra.devlogcommon.dto.request.UserRequest;
import ru.rabtra.devlogcommon.dto.response.ProjectResponse;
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

        try {
            ResponseEntity<ProjectResponse> project = projectApiClient
                    .createProject(new CreateProjectRequest(projectRequest, userRequest));
            if (project.getStatusCode().is2xxSuccessful()) {
                messageSender.sendMessage(chatId, "Проект успешно создан!");
            } else if (project.getStatusCode().is4xxClientError()) {
                messageSender.sendMessage(chatId, "Ошибка в данных. Проверьте имя проекта.");
            } else if (project.getStatusCode().is5xxServerError()) {
                messageSender.sendMessage(chatId, "Ошибка на сервере. Попробуйте позже.");
            }
        } catch(Exception ex) {
            log.error("Error creating project: {}", ex.getMessage());
            messageSender.sendMessage(chatId, "Произошла ошибка. Попробуйте позже.");
        }
        botStateService.setState(chatId, BotStatesEnum.DEFAULT);
        botStateService.deleteTempData(chatId, "name");
    }
}

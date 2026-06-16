package ru.rabtra.devlogtelegram.handler.state;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import ru.rabtra.devlogcommon.dto.request.CreateProjectRequest;
import ru.rabtra.devlogcommon.dto.request.ProjectRequest;
import ru.rabtra.devlogcommon.dto.request.UserRequest;
import ru.rabtra.devlogcommon.dto.response.ProjectResponse;
import ru.rabtra.devlogtelegram.client.ProjectApiClient;
import ru.rabtra.devlogtelegram.enums.BotStatesEnum;
import ru.rabtra.devlogtelegram.service.BotStateService;

@Component
@RequiredArgsConstructor
public class WaitingProjectNameHandler implements StateHandler {

    private final BotStateService botStateService;
    private final ProjectApiClient projectApiClient;
    private final TelegramClient telegramClient;

    @SneakyThrows
    @Override
    public void handle(Message message) {
        Long chatId = message.getChatId();
        String leadName = botStateService.getTempData(chatId, "name");
        Long leadTelegramId = message.getFrom().getId();
        String projectName = message.getText();

        System.out.println("=== PROJECT CREATION ===");
        System.out.println("leadName: '" + leadName + "'");
        System.out.println("leadTelegramId: " + leadTelegramId);
        System.out.println("projectName: '" + projectName + "'");

        if (leadName == null) {
            System.out.println("!!! WARNING: leadName is NULL !!!");
            // Можно запросить имя заново или использовать дефолт
            leadName = "Пользователь";
        }

        ProjectRequest projectRequest = ProjectRequest.builder()
                .name(projectName)
                .build();
        UserRequest userRequest = UserRequest.builder()
                .telegramId(leadTelegramId)
                .name(leadName)
                .build();

        ProjectResponse project = projectApiClient.createProject(new CreateProjectRequest(projectRequest, userRequest));
        System.out.println(project);
        botStateService.deleteTempData(chatId, "name");
        botStateService.setState(chatId, BotStatesEnum.DEFAULT);

        telegramClient.execute(
                SendMessage.builder()
                        .chatId(chatId)
                        .text("Проект успешно создан!")
                        .build()
        );
    }
}

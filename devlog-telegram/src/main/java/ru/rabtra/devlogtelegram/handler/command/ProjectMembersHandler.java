package ru.rabtra.devlogtelegram.handler.command;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardRow;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import ru.rabtra.devlogcommon.dto.ProjectMemberDto;
import ru.rabtra.devlogtelegram.client.ProjectApiClient;
import ru.rabtra.devlogtelegram.service.BotStateService;

import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ProjectMembersHandler implements CommandHandler {

    private final BotStateService botStateService;
    private final TelegramClient telegramClient;
    private final ProjectApiClient projectApiClient;

    @Override
    @SneakyThrows
    public void handle(Message message) {
        Long chatId = message.getChatId();
        Long projectId = Long.parseLong(botStateService.getTempData(chatId, "projectId"));
        List<ProjectMemberDto> projectMembers = projectApiClient.getProjectMembers(projectId);
        List<InlineKeyboardRow> rows = new ArrayList<>();
        InlineKeyboardRow row = new InlineKeyboardRow();
        int counter = 0;
        for (var member : projectMembers) {
            InlineKeyboardButton button = InlineKeyboardButton.builder()
                    .text(member.getName())
                    .callbackData("member:" + member.getId().toString())
                    .build();
            row.add(button);
            if (++counter == 2) {
                rows.add(row);
                counter = 0;
                row = new InlineKeyboardRow();
            }
        }
        if (!row.isEmpty()) {
            rows.add(row);
        }

        telegramClient.execute(
                SendMessage.builder()
                        .chatId(chatId)
                        .text("Участники проекта")
                        .replyMarkup(new InlineKeyboardMarkup(rows))
                        .build()
        );
    }
}

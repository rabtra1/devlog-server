package ru.rabtra.devlogtelegram.handler.command;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import ru.rabtra.devlogcommon.dto.ProjectMemberDto;
import ru.rabtra.devlogtelegram.client.ProjectApiClient;
import ru.rabtra.devlogtelegram.service.BotStateService;
import ru.rabtra.devlogtelegram.util.KeyboardUtils;
import ru.rabtra.devlogtelegram.util.MessageSender;
import ru.rabtra.devlogtelegram.util.ParseUtils;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
public class ReportsCommandHandler implements CommandHandler {

    private final BotStateService botStateService;
    private final ProjectApiClient projectApiClient;
    private final MessageSender messageSender;
    private final ParseUtils parseUtils;
    private static final int BUTTONS_PER_ROW = 2;

    @Override
    public void handle(Message message) {
        Long chatId = message.getChatId();

        Optional<Long> optProjectId = parseUtils.parseLong(botStateService.getTempData(chatId, "projectId"), chatId);
        if (optProjectId.isEmpty()) return;
        Long projectId = optProjectId.get();

        List<ProjectMemberDto> projectMembers = projectApiClient.getProjectMembers(projectId);
        if (projectMembers.size() <= 1) {
            messageSender.sendMessage(chatId, "Участники проекта не найдены!");
            return;
        }

        List<InlineKeyboardButton> keyboardButtons = projectMembers.stream()
                        .filter(member -> !Objects.equals(member.getTelegramId(), message.getFrom().getId()))
                        .map(member -> InlineKeyboardButton.builder()
                                .text(member.getName())
                                .callbackData("reports:" + member.getId())
                                .build()
                        )
                        .collect(Collectors.toList());
        InlineKeyboardMarkup keyboardMarkup = KeyboardUtils.createKeyboard(keyboardButtons, BUTTONS_PER_ROW);

        messageSender.sendMessage(chatId, "Выберите разработчика", keyboardMarkup);
    }
}

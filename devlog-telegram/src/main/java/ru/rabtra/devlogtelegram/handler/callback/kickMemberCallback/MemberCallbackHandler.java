package ru.rabtra.devlogtelegram.handler.callback.kickMemberCallback;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardRow;
import ru.rabtra.devlogtelegram.client.ProjectApiClient;
import ru.rabtra.devlogtelegram.client.UserApiClient;
import ru.rabtra.devlogtelegram.handler.callback.CallbackHandler;
import ru.rabtra.devlogtelegram.service.BotStateService;
import ru.rabtra.devlogtelegram.util.MessageSender;
import ru.rabtra.devlogtelegram.util.ParseUtils;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Slf4j
public class MemberCallbackHandler implements CallbackHandler {

    private final UserApiClient userApiClient;
    private final MessageSender messageSender;
    private final BotStateService botStateService;
    private final ParseUtils parseUtils;

    @Override
    public void handle(CallbackQuery callback) {
        Long chatId = callback.getMessage().getChatId();
        String data = callback.getData();

        Optional<Long> optUserId = parseUtils.parseId(data, chatId);
        if (optUserId.isEmpty()) return;
        Long userId = optUserId.get();

        userApiClient.findByUserId(userId)
                .ifPresentOrElse(
                    user -> userExists(chatId, user.getId(), user.getTelegramChatId()),
                        () -> userNotExists(chatId)
                );
    }

    private void userExists(Long chatId, Long userId, Long devTelegramChatId) {
        botStateService.setTempData(chatId, "devTelegramChatId", String.valueOf(devTelegramChatId), 10);
        InlineKeyboardButton kickButton = InlineKeyboardButton.builder()
                .text("Выгнать")
                .callbackData("kick_member:" + userId)
                .build();
        InlineKeyboardButton backButton = InlineKeyboardButton.builder()
                .text("Назад")
                .callbackData("back_to_members")
                .build();
        List<InlineKeyboardRow> rows = List.of(
                new InlineKeyboardRow(kickButton),
                new InlineKeyboardRow(backButton)
        );
        messageSender.sendMessage(chatId, "Выберите действие", new InlineKeyboardMarkup(rows));
    }

    private void userNotExists(Long chatId) {
        messageSender.sendMessage(chatId, "Этот пользователь не участник проекта!");
    }
}

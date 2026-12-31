package ru.rabtra.devlogtelegram.handler.callback.reportCallback;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import ru.rabtra.devlogcommon.dto.response.DailyReportResponse;
import ru.rabtra.devlogtelegram.client.DailyReportApiClient;
import ru.rabtra.devlogtelegram.handler.callback.CallbackHandler;
import ru.rabtra.devlogtelegram.util.KeyboardUtils;
import ru.rabtra.devlogtelegram.util.MessageSender;
import ru.rabtra.devlogtelegram.util.ParseUtils;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
public class ReportsCallbackHandler implements CallbackHandler {

    private final DailyReportApiClient reportApiClient;
    private final MessageSender messageSender;
    private final ParseUtils parseUtils;
    private static final int BUTTONS_PER_ROW = 4;

    @Override
    public void handle(CallbackQuery callback) {
        Long chatId = callback.getMessage().getChatId();
        String data = callback.getData();

        Optional<Long> optUserId = parseUtils.parseId(data, chatId);
        if (optUserId.isEmpty()) return;
        Long userId = optUserId.get();

        List<DailyReportResponse> reports = reportApiClient.getByUserId(userId);
        if (reports.isEmpty()) {
            messageSender.sendMessage(chatId, "Для данного пользователя отчетов не найдено!");
            return;
        }

        List<InlineKeyboardButton> keyboardButtons = reports.stream()
                        .map(report -> InlineKeyboardButton.builder()
                                .text(report.getDate().toString())
                                .callbackData("userReport:" + report.getId())
                                .build()
                        )
                        .collect(Collectors.toList());
        InlineKeyboardMarkup keyboardMarkup = KeyboardUtils.createKeyboard(keyboardButtons, BUTTONS_PER_ROW);

        messageSender.sendMessage(chatId, "Найденные отчеты", keyboardMarkup);
    }
}

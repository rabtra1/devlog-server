package ru.rabtra.devlogtelegram.handler.callback.reportCallback;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import ru.rabtra.devlogcommon.dto.response.DailyReportResponse;
import ru.rabtra.devlogtelegram.client.AiClient;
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
public class UserReportCallbackHandler implements CallbackHandler {

    private static final int BUTTONS_PER_ROW = 2;

    private final DailyReportApiClient dailyReportApiClient;
    private final MessageSender messageSender;
    private final ParseUtils parseUtils;
    private final List<AiClient> agents;

    @Override
    public void handle(CallbackQuery callback) {
        Long chatId = callback.getMessage().getChatId();
        String data = callback.getData();

        Optional<Long> optReportId = parseUtils.parseId(data, chatId);
        if (optReportId.isEmpty()) {
            log.error("Failed to get a report id for chat {}", chatId);
            messageSender.sendMessage(chatId, "Ошибка данных. Не получилось найти отчет. Попробуйте снова...");
            return;
        }
        Long reportId = optReportId.get();

        dailyReportApiClient.getByReportId(reportId)
                .ifPresentOrElse(
                        report -> reportExists(chatId, report),
                        () -> reportNotExists(chatId)
                );
    }

    public void reportExists(Long chatId, DailyReportResponse report) {
        if (report.getAiGeneratedReport() != null) {
            messageSender.sendMessage(chatId, report.getAiGeneratedReport());
            return;
        }
        List<InlineKeyboardButton> buttons = agents.stream()
                .map(el -> InlineKeyboardButton.builder()
                        .text(el.getName())
                        .callbackData(el.getId() + ":" + report.getId())
                        .build()
                )
                .collect(Collectors.toList());
        InlineKeyboardMarkup keyboardMarkup = KeyboardUtils.createKeyboard(buttons, BUTTONS_PER_ROW);
        messageSender.sendMessage(chatId, "Выберите ИИ агента", keyboardMarkup);
    }

    public void reportNotExists(Long chatId) {
        log.warn("Failed to find a report for chat {}.", chatId);
        messageSender.sendMessage(chatId, "Отчет не был найден, попробуйте снова.");
    }
}

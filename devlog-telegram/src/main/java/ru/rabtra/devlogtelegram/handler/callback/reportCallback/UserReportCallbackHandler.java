package ru.rabtra.devlogtelegram.handler.callback.reportCallback;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import ru.rabtra.devlogcommon.dto.response.DailyReportResponse;
import ru.rabtra.devlogtelegram.client.DailyReportApiClient;
import ru.rabtra.devlogtelegram.handler.callback.CallbackHandler;
import ru.rabtra.devlogtelegram.service.AiReportService;
import ru.rabtra.devlogtelegram.util.MessageSender;
import ru.rabtra.devlogtelegram.util.ParseUtils;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Slf4j
public class UserReportCallbackHandler implements CallbackHandler {

    private final DailyReportApiClient dailyReportApiClient;
    private final AiReportService aiReportService;
    private final TelegramClient client;
    private final MessageSender messageSender;
    private final ParseUtils parseUtils;

    @Override
    public void handle(CallbackQuery callback) {
        Long chatId = callback.getMessage().getChatId();
        String data = callback.getData();

        Optional<Long> optReportId = parseUtils.parseId(data, chatId);
        if (optReportId.isEmpty()) return;
        Long reportId = optReportId.get();

        dailyReportApiClient.getByReportId(reportId)
                .ifPresentOrElse(
                        report -> reportExists(chatId, report),
                        () -> reportNotExists(chatId)
                );
    }

    public void reportExists(Long chatId, DailyReportResponse userReport) {
        String aiReport = aiReportService.generateReport(userReport);
        try {
            client.execute(
                    SendMessage.builder()
                            .chatId(chatId)
                            .text(aiReport)
                            .parseMode("Markdown")
                            .build()
            );
        } catch (TelegramApiException e) {
            log.warn("Failed to send a report with id {} for chat {}", userReport.getId(), chatId);
            messageSender.sendMessage(chatId, "Не получилось отправить отчет, попробуйте снова.");
        }
    }

    public void reportNotExists(Long chatId) {
        messageSender.sendMessage(chatId, "Отчет не был найден, попробуйте снова.");
    }
}

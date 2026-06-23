package ru.rabtra.devlogtelegram.handler.callback;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import ru.rabtra.devlogcommon.dto.response.DailyReportResponse;
import ru.rabtra.devlogtelegram.client.DailyReportApiClient;
import ru.rabtra.devlogtelegram.service.AiReportService;

@Component
@RequiredArgsConstructor
public class UserReportCallbackHandler implements CallbackHandler {

    private final DailyReportApiClient dailyReportApiClient;
    private final AiReportService aiReportService;
    private final TelegramClient client;

    @Override
    @SneakyThrows
    public void handle(CallbackQuery callback) {
        String data = callback.getData();
        Long reportId;
        try {
            reportId = Long.parseLong(data.substring(data.indexOf(":") + 1));
        } catch (NumberFormatException e) {
            System.err.println("Invalid report ID[UserReportCallbackHandler]");
            return;
        }

        //TODO: СДЕЛАТЬ ТАК ЧТОБЫ НЕ ВЫБРАСЫВАЛОСЬ ИСКЛЮЧЕНИЕ, А ОТПРАЛЯЛОСЬ СООБЩЕНИЕ ПОЛЬЗОВАТЕЛЮ
        DailyReportResponse userReport = dailyReportApiClient.getByReportId(reportId)
                .orElseThrow(() -> new EntityNotFoundException("Report not found"));

        String aiReport = aiReportService.generateReport(userReport);
        client.execute(
                SendMessage.builder()
                        .chatId(callback.getMessage().getChatId())
                        .text(aiReport)
                        .parseMode("Markdown")
                        .build()
        );
    }
}

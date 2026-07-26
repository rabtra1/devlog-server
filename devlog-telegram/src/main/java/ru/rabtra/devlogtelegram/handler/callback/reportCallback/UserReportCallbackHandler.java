package ru.rabtra.devlogtelegram.handler.callback.reportCallback;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import ru.rabtra.devlogcommon.dto.response.DailyReportResponse;
import ru.rabtra.devlogtelegram.client.DailyReportApiClient;
import ru.rabtra.devlogtelegram.handler.callback.CallbackHandler;
import ru.rabtra.devlogtelegram.util.MessageSender;
import ru.rabtra.devlogtelegram.util.ParseUtils;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Slf4j
public class UserReportCallbackHandler implements CallbackHandler {

    private final DailyReportApiClient dailyReportApiClient;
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
        ResponseEntity<DailyReportResponse> response = dailyReportApiClient.generateAi(userReport.getId());
        if (response.getStatusCode().isSameCodeAs(HttpStatus.INTERNAL_SERVER_ERROR)) {
            messageSender.sendMessage(chatId, "Произошла ошибка на сервере. Попробуйте позже.");
            return;
        }
        String aiReport = Optional.ofNullable(response.getBody())
                .map(DailyReportResponse::getAiGeneratedReport)
                .orElse("Не удалось сгенерировать отчет. Попробуйте еще раз");

        String safeReport = escapeMarkdown(aiReport);
        try {
            client.execute(
                    SendMessage.builder()
                            .chatId(chatId)
                            .text(aiReport)
                            .parseMode("HTML")
                            .build()
            );
        } catch (TelegramApiException e) {
            log.warn("Failed to send a report with id {} for chat {}", userReport.getId(), chatId, e);
            messageSender.sendMessage(chatId, "Не получилось отправить отчет, попробуйте снова.");
        }
    }

    public void reportNotExists(Long chatId) {
        messageSender.sendMessage(chatId, "Отчет не был найден, попробуйте снова.");
    }

    private String escapeMarkdown(String text) {
        return text
                .replace("<", "\\<")
                .replace("&", "\\&")
                .replace(">", "\\>");
    }

    private String safeMarkdown(String text) {
        return text
                .replace("\\", "\\\\")
                .replace("_", "\\_")
                .replace("*", "\\*")
                .replace("[", "\\[")
                .replace("]", "\\]")
                .replace("(", "\\(")
                .replace(")", "\\)")
                .replace("~", "\\~")
                .replace("`", "\\`")
                .replace(">", "\\>")
                .replace("#", "\\#")
                .replace("+", "\\+")
                .replace("-", "\\-")
                .replace("=", "\\=")
                .replace("|", "\\|")
                .replace("{", "\\{")
                .replace("}", "\\}")
                .replace(".", "\\.")
                .replace("!", "\\!")
                .replace("-", "\\-");
    }
}

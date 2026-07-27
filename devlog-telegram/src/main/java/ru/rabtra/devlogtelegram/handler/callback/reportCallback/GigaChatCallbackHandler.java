package ru.rabtra.devlogtelegram.handler.callback.reportCallback;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import ru.rabtra.devlogcommon.dto.response.DailyReportResponse;
import ru.rabtra.devlogtelegram.client.impl.GigaChatAiClientImpl;
import ru.rabtra.devlogtelegram.handler.callback.CallbackHandler;
import ru.rabtra.devlogtelegram.util.MessageSender;
import ru.rabtra.devlogtelegram.util.ParseUtils;

import java.util.Optional;

@Component
@Slf4j
@RequiredArgsConstructor
public class GigaChatCallbackHandler implements CallbackHandler {
    private final GigaChatAiClientImpl gigaChatClient;
    private final MessageSender messageSender;
    private final ParseUtils parseUtils;

    @Override
    public void handle(CallbackQuery callback) {
        Long chatId = callback.getMessage().getChatId();
        String callbackData = callback.getData();
        Optional<Long> optReportId = parseUtils.parseId(callbackData, chatId);
        if (optReportId.isEmpty()) {
            log.error("Failed to get a report id for chat {}", chatId);
            messageSender.sendMessage(chatId, "Ошибка данных. Не получилось найти отчет. Попробуйте снова...");
            return;
        }
        long reportId = optReportId.get();
        ResponseEntity<DailyReportResponse> response = gigaChatClient.getAiReport(reportId);
        if (response.getStatusCode().isSameCodeAs(HttpStatus.INTERNAL_SERVER_ERROR)) {
            messageSender.sendMessage(chatId, "Произошла ошибка на сервере. Попробуйте позже.");
            return;
        }

        String aiReport = Optional.ofNullable(response.getBody())
                .map(DailyReportResponse::getAiGeneratedReport)
                .orElse("Не удалось сгенерировать отчет. Попробуйте еще раз");

        messageSender.sendMessage(chatId, aiReport);
    }
}

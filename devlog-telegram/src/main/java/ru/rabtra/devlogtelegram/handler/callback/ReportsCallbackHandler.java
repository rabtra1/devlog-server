package ru.rabtra.devlogtelegram.handler.callback;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardRow;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import ru.rabtra.devlogcommon.dto.response.DailyReportResponse;
import ru.rabtra.devlogtelegram.client.DailyReportApiClient;

import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ReportsCallbackHandler implements CallbackHandler {

    private final TelegramClient client;
    private final DailyReportApiClient reportApiClient;

    @Override
    @SneakyThrows
    public void handle(CallbackQuery callback) {
        Long chatId = callback.getMessage().getChatId();
        String data = callback.getData();
        long userId;
        try {
            userId = Long.parseLong(data.substring(data.indexOf(":") + 1));
        } catch (NumberFormatException e) {
            System.err.println("Could not parse userId[ReportsCallbackHandler]: " + data);
            return;
        }
        List<DailyReportResponse> reports = reportApiClient.getByUserId(userId);

        if (reports.isEmpty()) {
            client.execute(
                    SendMessage.builder()
                            .chatId(chatId)
                            .text("Для данного пользователя отчетов не найдено!")
                            .build()
            );
        }

        List<InlineKeyboardRow> rows = new ArrayList<>();
        InlineKeyboardRow row = new InlineKeyboardRow();
        int counter = 0;
        for (var report : reports) {
            InlineKeyboardButton button = InlineKeyboardButton.builder()
                    .text(report.getDate().toString())
                    .callbackData("userReport:" + report.getId())
                    .build();
            row.add(button);
            if (++counter == 4) {
                rows.add(row);
                row = new InlineKeyboardRow();
                counter = 0;
            }
        }
        if (!row.isEmpty()) {
            rows.add(row);
        }

        client.execute(
                SendMessage.builder()
                        .chatId(chatId)
                        .text("Найденные отчеты")
                        .replyMarkup(new InlineKeyboardMarkup(rows))
                        .build()
        );
    }
}

package ru.rabtra.devlogtelegram.handler.callback;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;

@Component
@RequiredArgsConstructor
public class UserReportCallbackHandler implements CallbackHandler {


    @Override
    @SneakyThrows
    public void handle(CallbackQuery callback) {
        String data = callback.getData();
        Long reposrtId;
        try {
            reposrtId = Long.parseLong(data.substring(data.indexOf(":") + 1));
        } catch (NumberFormatException e) {
            System.err.println("Invalid report ID[UserReportCallbackHandler]");
        }


    }


}

package ru.rabtra.devlogtelegram.bot;

import org.springframework.stereotype.Component;
import org.telegram.telegrambots.longpolling.interfaces.LongPollingUpdateConsumer;
import org.telegram.telegrambots.longpolling.starter.SpringLongPollingBot;
import ru.rabtra.devlogtelegram.config.BotProperties;

@Component
public class TelegramBot implements SpringLongPollingBot {

    private final BotProperties botProperties;
    private final UpdateRouter updateRouter;

    public TelegramBot(BotProperties botProperties, UpdateRouter updateRouter) {
        this.botProperties = botProperties;
        this.updateRouter = updateRouter;
    }

    @Override
    public String getBotToken() {
        return botProperties.token();
    }

    @Override
    public LongPollingUpdateConsumer getUpdatesConsumer() {
        return updateRouter;
    }
}

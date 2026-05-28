package ru.rabtra.devlogtelegram.handler.command;

import lombok.SneakyThrows;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import ru.rabtra.devlogtelegram.config.BotProperties;

@Component
public class StartCommandHandler implements CommandHandler {

    private final TelegramClient client;
    private final BotProperties botProperties;

    public StartCommandHandler(BotProperties botProperties) {
        this.botProperties = botProperties;
        this.client = new OkHttpTelegramClient(botProperties.token());
    }

    @SneakyThrows
    @Override
    public void handle(Message message) {
        client.execute(
                SendMessage.builder()
                        .text("Hello")
                        .chatId(message.getChatId())
                        .build()
        );
    }
    
}

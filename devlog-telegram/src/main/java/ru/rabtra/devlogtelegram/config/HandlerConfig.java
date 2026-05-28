package ru.rabtra.devlogtelegram.config;

import java.util.Map;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import ru.rabtra.devlogtelegram.enums.BotStatesEnum;
import ru.rabtra.devlogtelegram.handler.callback.AcceptMemberHandler;
import ru.rabtra.devlogtelegram.handler.callback.CallbackHandler;
import ru.rabtra.devlogtelegram.handler.callback.RejectMemberHandler;
import ru.rabtra.devlogtelegram.handler.command.CommandHandler;
import ru.rabtra.devlogtelegram.handler.command.DevRoleHandler;
import ru.rabtra.devlogtelegram.handler.command.LeadRoleHandler;
import ru.rabtra.devlogtelegram.handler.command.StartCommandHandler;
import ru.rabtra.devlogtelegram.handler.state.StateHandler;
import ru.rabtra.devlogtelegram.handler.state.WaitingNameDevHandler;
import ru.rabtra.devlogtelegram.handler.state.WaitingNameLeadHandler;
import ru.rabtra.devlogtelegram.handler.state.WaitingTokenHandler;

@Configuration
public class HandlerConfig {

    @Bean
    public Map<String, CommandHandler> commandHandlers(
        StartCommandHandler start,
        LeadRoleHandler lead,
        DevRoleHandler dev
    ) {
        return Map.<String, CommandHandler>of(
            "/start", start,
            "Я тимлид", lead,
            "Я разработчик", dev
        );
    }

    @Bean
    public Map<BotStatesEnum, StateHandler> stateHandlers(
        WaitingNameLeadHandler nameLeadHandler,
        WaitingNameDevHandler nameDevHandler,
        WaitingTokenHandler tokenHandler
    ) {
        return Map.<BotStatesEnum, StateHandler>of(
            BotStatesEnum.WAITING_FOR_NAME_LEAD, nameLeadHandler,
            BotStatesEnum.WAITING_FOR_NAME_DEV, nameDevHandler,
            BotStatesEnum.WAITING_FOR_PROJECT_TOKEN, tokenHandler
        );
    }

    @Bean
    public Map<String, CallbackHandler> callbackHandlers(
            AcceptMemberHandler accept,
            RejectMemberHandler reject
    ) {
        return Map.of(
            "accept_member", accept,
            "reject_member", reject
        );
    }
    
}

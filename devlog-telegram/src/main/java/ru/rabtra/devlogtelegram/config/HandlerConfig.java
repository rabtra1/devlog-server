package ru.rabtra.devlogtelegram.config;

import java.util.Map;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import ru.rabtra.devlogtelegram.enums.BotStatesEnum;
import ru.rabtra.devlogtelegram.handler.callback.*;
import ru.rabtra.devlogtelegram.handler.command.*;
import ru.rabtra.devlogtelegram.handler.state.*;

@Configuration
public class HandlerConfig {

    @Bean
    public Map<String, CommandHandler> commandHandlers(
        StartCommandHandler start,
        LeadRoleHandler lead,
        DevRoleHandler dev,
        MenuCommandHandler menu,
        ProjectTokenHandler token,
        ProjectMembersHandler members,
        ReportsCommandHandler reports
    ) {
        return Map.<String, CommandHandler>of(
            "/start", start,
            "Я тимлид", lead,
            "Я разработчик", dev,
            "Главное меню", menu,
            "Уникальный токен", token,
            "Участники", members,
            "Отчеты", reports
        );
    }

    @Bean
    public Map<BotStatesEnum, StateHandler> stateHandlers(
        WaitingNameLeadHandler nameLeadHandler,
        WaitingNameDevHandler nameDevHandler,
        WaitingTokenHandler tokenHandler,
        WaitingProjectNameHandler projectNameHandler
    ) {
        return Map.<BotStatesEnum, StateHandler>of(
            BotStatesEnum.WAITING_FOR_NAME_LEAD, nameLeadHandler,
            BotStatesEnum.WAITING_FOR_NAME_DEV, nameDevHandler,
            BotStatesEnum.WAITING_FOR_PROJECT_TOKEN, tokenHandler,
            BotStatesEnum.WAITING_FOR_PROJECT_NAME, projectNameHandler
        );
    }

    @Bean
    public Map<String, CallbackHandler> callbackHandlers(
            AcceptMemberHandler accept,
            RejectMemberHandler reject,
            SelectProjectHandler selectProject,
            CreateProjectHandler createProject,
            ReportsCallbackHandler reports,
            UserReportCallbackHandler userReport
    ) {
        return Map.of(
            "accept_member", accept,
            "reject_member", reject,
            "select_project", selectProject,
            "create_project", createProject,
            "reports", reports,
            "userReport", userReport
        );
    }
    
}

package ru.rabtra.devlogtelegram.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.rabtra.devlogtelegram.enums.BotStatesEnum;
import ru.rabtra.devlogtelegram.handler.callback.*;
import ru.rabtra.devlogtelegram.handler.callback.kickMemberCallback.BackToMembersCallbackHandler;
import ru.rabtra.devlogtelegram.handler.callback.kickMemberCallback.KickMemberCallbackHandler;
import ru.rabtra.devlogtelegram.handler.callback.kickMemberCallback.MemberCallbackHandler;
import ru.rabtra.devlogtelegram.handler.callback.reportCallback.GeminiCallbackHandler;
import ru.rabtra.devlogtelegram.handler.callback.reportCallback.GigaChatCallbackHandler;
import ru.rabtra.devlogtelegram.handler.callback.reportCallback.ReportsCallbackHandler;
import ru.rabtra.devlogtelegram.handler.callback.reportCallback.UserReportCallbackHandler;
import ru.rabtra.devlogtelegram.handler.command.*;
import ru.rabtra.devlogtelegram.handler.state.*;

import java.util.Map;

@Configuration
public class HandlerConfig {

    @Bean
    public Map<String, CommandHandler> commandHandlers(
        StartCommandHandler start,
        LeadRoleHandler lead,
        DevRoleHandler dev,
        ProjectTokenHandler token,
        ProjectMembersHandler members,
        ReportsCommandHandler reports,
        BackToStartMenu backToStartMenu,
        JoinProjectCommandHandler joinProject
    ) {
        return Map.of(
            "/start", start,
            "Я тимлид", lead,
            "Я разработчик", dev,
            "Уникальный токен", token,
            "Участники", members,
            "Отчеты", reports,
            "Назад к выбору проекта", backToStartMenu,
            "Вступить в проект", joinProject
        );
    }

    @Bean
    public Map<BotStatesEnum, StateHandler> stateHandlers(
        WaitingNameLeadHandler nameLeadHandler,
        WaitingNameDevHandler nameDevHandler,
        WaitingTokenHandler tokenHandler,
        WaitingProjectNameHandler projectNameHandler
    ) {
        return Map.of(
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
            UserReportCallbackHandler userReport,
            MemberCallbackHandler member,
            KickMemberCallbackHandler kickMember,
            BackToMembersCallbackHandler backToMembers,
            GeminiCallbackHandler gemini,
            GigaChatCallbackHandler gigaChat
    ) {
        return Map.ofEntries(
                Map.entry("accept_member", accept),
                Map.entry("reject_member", reject),
                Map.entry("select_project", selectProject),
                Map.entry("create_project", createProject),
                Map.entry("reports", reports),
                Map.entry("userReport", userReport),
                Map.entry("member", member),
                Map.entry("kick_member", kickMember),
                Map.entry("back_to_members", backToMembers),
                Map.entry("gemini", gemini),
                Map.entry("gigachat", gigaChat)
        );
    }
    
}

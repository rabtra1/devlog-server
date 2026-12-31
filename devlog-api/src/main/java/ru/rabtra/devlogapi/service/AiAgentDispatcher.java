package ru.rabtra.devlogapi.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class AiAgentDispatcher {

    @Value("${ai.default.agent}")
    private String defaultAgent;
    private final Map<String, AiReportService> agents = new HashMap<>();

    public AiAgentDispatcher(List<AiReportService> services) {
        for (var service : services) {
            agents.put(service.getName(), service);
        }
    }

    public AiReportService dispatch(String param) {
        if (param == null || param.isBlank()) {
            return agents.get(defaultAgent);
        }
        return agents.getOrDefault(param, agents.get(defaultAgent));
    }
}

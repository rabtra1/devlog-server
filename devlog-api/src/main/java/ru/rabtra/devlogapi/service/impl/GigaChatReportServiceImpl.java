package ru.rabtra.devlogapi.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.rabtra.devlogapi.client.GigaChatAiClient;
import ru.rabtra.devlogapi.dto.gigachat.response.ChoicesDto;
import ru.rabtra.devlogapi.dto.gigachat.response.GigaChatResponseDto;
import ru.rabtra.devlogapi.service.AiReportService;
import ru.rabtra.devlogapi.util.ReaderUtils;

@Service(value = "gigachat")
@RequiredArgsConstructor
@Slf4j
public class GigaChatReportServiceImpl implements AiReportService {

    private final GigaChatAiClient client;
    private final ReaderUtils readerUtils;

    @Override
    public String generateReport(String jsonData) {
        try {
            String prompt = readerUtils.getCachedPrompt();
            GigaChatResponseDto content = client.generateContent(prompt, jsonData);
            if (content == null || content.choices() == null || content.choices().isEmpty()) {
                return null;
            }
            ChoicesDto choice = content.choices().getFirst();
            return choice.message().content();
        } catch (Exception e) {
            log.error("Error generating AI report: {}", e.getMessage(), e);
            return null;
        }
    }

    @Override
    public String getName() {
        return "gigachat";
    }
}

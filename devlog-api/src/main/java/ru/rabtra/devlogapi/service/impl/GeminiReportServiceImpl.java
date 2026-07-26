package ru.rabtra.devlogapi.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.rabtra.devlogapi.client.GeminiAiClient;
import ru.rabtra.devlogapi.service.AiReportService;
import ru.rabtra.devlogapi.util.ReaderUtils;

@Service(value = "gemini")
@RequiredArgsConstructor
@Slf4j
public class GeminiReportServiceImpl implements AiReportService {
    private final GeminiAiClient geminiAiClient;
    private final ReaderUtils readerUtils;

    @Override
    public String generateReport(String jsonData) {
        try {
            String prompt = readerUtils.getCachedPrompt();
            return geminiAiClient.generateContent(prompt, jsonData);
        } catch (Exception e) {
            log.error("Ошибка при генерации AI отчета: {}", e.getMessage(), e);
            return null;
        }
    }

    @Override
    public String getName() {
        return "gemini";
    }
}

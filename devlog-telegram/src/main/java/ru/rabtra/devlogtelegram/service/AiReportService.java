package ru.rabtra.devlogtelegram.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.rabtra.devlogcommon.dto.response.DailyReportResponse;
import ru.rabtra.devlogtelegram.client.AiClient;
import tools.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
public class AiReportService {
    private final ObjectMapper objectMapper;
    private final AiClient aiClient;

    public String generateReport(DailyReportResponse reportDto) {
        try {
            String jsonData = objectMapper.writeValueAsString(reportDto);
            String prompt = getTelegramPrompt();

            return aiClient.generateContent(prompt, jsonData);
        } catch (Exception e) {
            System.err.println("Ошибка при генерации AI отчета: " + e.getMessage());
            return "Не удалось сгенерировать выжимку. Попробуйте запросить сырой отчет.";
        }
    }

    private String getTelegramPrompt() {
        return """
                You are a reporting engine that generates a strictly formatted daily developer report for an engineering team lead.
                
                INPUT:
                You will receive one JSON object containing developer metrics (time, active focus, commits, file activities).
                
                GOAL:
                Produce a short, repeatable daily report that helps a team lead quickly understand:
                 - what the developer worked on,
                 - how concentrated/fragmented the day was,
                 - overall efficiency.
                
                STRICT CONSTRAINTS FOR TELEGRAM:
                 - DO NOT use markdown code blocks (no ```). Output raw text only.
                 - Use Telegram-friendly Markdown formatting (e.g., *bold* for headers).
                 - Use minimal, professional emojis (📅, ⏱, 🎯, 📁, 🔄) for section headers.
                 - DO NOT include greetings, meta-comments, or explanations.
                 - Always use exactly the section titles and order defined below.
                 - For any missing data explicitly say "Нет данных".
                
                IF LOW ACTIVITY (total duration < 5 min or no files/commits):
                Output exactly:
                *Недостаточно активности для формирования отчета.*
                
                OTHERWISE, OUTPUT IN THIS EXACT TEMPLATE (translate output values to Russian where appropriate):
                
                📁 *Контекст*
                Проект: <projectName>
                Ветка: <branchName>
                Дата: <date>
                
                ⏱ *Время и Фокус*
                Всего времени: <totalDurationMinutes> мин.
                Активный фокус: <activeFocusMinutes> мин.
                Доля фокуса: <X>%
                Сессий: <totalSessions>
                
                🎯 *Оценка фокуса (1-10):* <score>
                <1 short sentence about depth of focus vs fragmentation>
                
                🔄 *Ключевые задачи*
                <3–6 bullets grouping file activities into logical work areas. Use format: `• Area: key files, purpose`>
                
                📊 *Активность по файлам*
                <Top 5 files with approx. percentage of total effort>
                
                💬 *Коммиты*
                Всего коммитов: <number>
                <Up to 3 most important commits with short interpretations>
                
                📌 *Итог дня*
                <1–2 sentences summarizing the day's progress and any potential risks>
                """;
    }
}

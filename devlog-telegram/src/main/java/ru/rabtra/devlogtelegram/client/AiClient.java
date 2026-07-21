package ru.rabtra.devlogtelegram.client;

import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class AiClient {

    @Value("${ai.api.key}")
    private String apiKey;

    @Value("${ai.model}")
    private String aiModel;

    private Client client;

    @PostConstruct
    public void init() {
        this.client = Client
                .builder()
                .apiKey(apiKey)
                .build();
    }

    public String generateContent(String prompt, String jsonData) {
        String textToSend = prompt + "\n\nHere is data in JSON format: \n\n" + jsonData;
        try {

            GenerateContentResponse response = client.models.generateContent(
                    aiModel,
                    textToSend,
                    null
            );

            return response.text();
        } catch (Exception e) {
            log.error("Gemini API error: {}", e.getMessage(), e);
            return "Не удалось сгенерировать отчет от ИИ";
        }
    }

}

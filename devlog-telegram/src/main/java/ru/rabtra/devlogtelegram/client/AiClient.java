package ru.rabtra.devlogtelegram.client;

import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import jakarta.annotation.PostConstruct;

@Component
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
            System.err.println("Ошибка API Gemini: " + e.getMessage());
            throw new RuntimeException("Не удалось сгенерировать ответ от ИИ", e);
        }
    }

}

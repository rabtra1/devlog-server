package ru.rabtra.devlogapi.client;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import ru.rabtra.devlogapi.dto.gigachat.GigaChatRequestDto;
import ru.rabtra.devlogapi.dto.gigachat.MessageDto;
import ru.rabtra.devlogapi.dto.gigachat.response.GigaChatResponseDto;

import java.util.List;

@Component
@Slf4j
public class GigaChatAiClient {

    private RestClient restClient;

    @Value("${ai.gigachat.base-url}")
    private String baseUrl;

    @Value("${ai.gigachat.model}")
    private String model;

    @Value("${ai.gigachat.api.key}")
    private String accessToken;

    @PostConstruct
    public void init() {
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    public GigaChatResponseDto generateContent(String prompt, String jsonData) {
        String textToSend = prompt + "\n\nHere is data in JSON format: \n\n" + jsonData;
        GigaChatRequestDto requestDto = new GigaChatRequestDto(model, List.of(new MessageDto("user", textToSend)));
        try {
            return restClient.post()
                    .uri("/chat/completions")
                    .body(requestDto)
                    .retrieve()
                    .body(GigaChatResponseDto.class);
        } catch (RestClientException ex) {
            log.error("GigaChat API error", ex);
            return null;
        }
    }
}

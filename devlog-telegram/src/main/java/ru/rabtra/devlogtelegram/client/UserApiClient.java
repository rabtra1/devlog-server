package ru.rabtra.devlogtelegram.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;


@Component
public class UserApiClient {
    private final RestClient restClient;

    public UserApiClient(@Value("${api.base_url}") String baseUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();
    }
}

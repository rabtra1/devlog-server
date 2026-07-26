package ru.rabtra.devlogapi.dto.gigachat.response;

import java.util.List;

public record GigaChatResponseDto(List<ChoicesDto> choices, Long created, String model, String object, UsageResponse usage) {
}

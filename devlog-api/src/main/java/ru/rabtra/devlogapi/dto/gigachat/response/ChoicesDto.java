package ru.rabtra.devlogapi.dto.gigachat.response;

public record ChoicesDto(String finish_reason, Integer index, MessageResponse message) {
}

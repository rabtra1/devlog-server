package ru.rabtra.devlogapi.dto.gigachat;

import java.util.List;

public record GigaChatRequestDto(String model, List<MessageDto> messages) {
}

package ru.rabtra.devlogapi.dto.gigachat.response;

public record UsageResponse(
        Integer completion_tokens,
        Integer prompt_tokens,
        Integer system_tokens,
        Integer total_tokens
) {}

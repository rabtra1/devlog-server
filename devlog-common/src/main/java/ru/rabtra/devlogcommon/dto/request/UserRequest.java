package ru.rabtra.devlogcommon.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserRequest {

    @NotNull(message = "Telegram ID cannot be null.")
    private Long telegramId;

    @NotBlank(message = "Name cannot be empty.")
    @Size(max = 64, message = "Name must be less than 64 characters")
    private String name;

    @NotNull(message = "Telegram Chat ID cannot be null")
    private Long telegramChatId;
}
package ru.rabtra.devlogcommon.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ru.rabtra.devlogcommon.model.Role;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectMemberDto {
    private Long id;
    private String name;
    private Long telegramId;
    private Role role;
}

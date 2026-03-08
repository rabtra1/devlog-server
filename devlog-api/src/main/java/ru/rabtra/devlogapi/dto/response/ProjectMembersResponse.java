package ru.rabtra.devlogapi.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ru.rabtra.devlogcommon.model.Role;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectMembersResponse {
    private Long projectId;
    private Long userId;
    private Role role;
    private LocalDateTime joinedAt;
}

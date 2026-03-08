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
public class UserProjectDto {
    private Long projectId;
    private String projectName;
    private Role userRole;
}

package ru.rabtra.devlogcommon.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ru.rabtra.devlogcommon.model.Role;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectMembersRequest {

    @NotNull(message = "Project ID cannot be null.")
    @Positive(message = "Project ID must be positive.")
    private Long projectId;

    @NotNull(message = "User ID cannot be null.")
    @Positive(message = "User ID must be positive.")
    private Long userId;

    @NotNull(message = "Role cannot be null.")
    private Role role;

}

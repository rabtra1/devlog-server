package ru.rabtra.devlogcommon.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateProjectRequest {

    @Valid
    @NotNull
    private ProjectRequest projectRequest;

    @Valid
    @NotNull
    private UserRequest userRequest;

}

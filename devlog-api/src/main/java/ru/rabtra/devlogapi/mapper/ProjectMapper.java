package ru.rabtra.devlogapi.mapper;

import org.springframework.stereotype.Component;
import ru.rabtra.devlogapi.dto.request.ProjectRequest;
import ru.rabtra.devlogapi.dto.response.ProjectResponse;
import ru.rabtra.devlogcommon.model.Project;

@Component
public class ProjectMapper {

    public ProjectResponse toResponse(Project project) {
        return ProjectResponse.builder()
                .id(project.getId())
                .name(project.getName())
                .token(project.getToken())
                .build();
    }

    public Project toEntity(ProjectRequest projectRequest) {
        return Project.builder()
                .name(projectRequest.getName())
                .token(projectRequest.getToken())
                .build();
    }
}

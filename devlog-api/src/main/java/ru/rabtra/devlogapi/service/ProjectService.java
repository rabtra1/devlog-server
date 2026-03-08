package ru.rabtra.devlogapi.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.rabtra.devlogapi.dto.request.ProjectRequest;
import ru.rabtra.devlogapi.dto.response.ProjectResponse;
import ru.rabtra.devlogapi.mapper.ProjectMapper;
import ru.rabtra.devlogcommon.dto.UserProjectDto;
import ru.rabtra.devlogcommon.model.Project;
import ru.rabtra.devlogcommon.repository.ProjectRepository;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProjectService {
    private final ProjectRepository projectRepository;
    private final ProjectMapper mapper;

    public List<UserProjectDto> findProjectsByUserId(Long userId) {
        return projectRepository.findProjectsByUserId(userId);
    }

    public ProjectResponse save(ProjectRequest projectRequest) {
        Project entity = mapper.toEntity(projectRequest);
        entity.setToken(UUID.randomUUID().toString());
        Project project = projectRepository.save(entity);
        return mapper.toResponse(project);
    }

    public List<ProjectResponse> findAll() {
        return projectRepository.findAll()
                .stream()
                .map(mapper::toResponse)
                .toList();
    }
}

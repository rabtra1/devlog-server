package ru.rabtra.devlogapi.service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.rabtra.devlogcommon.dto.request.ProjectRequest;
import ru.rabtra.devlogcommon.dto.request.UserRequest;
import ru.rabtra.devlogcommon.dto.response.ProjectResponse;
import ru.rabtra.devlogcommon.dto.response.UserResponse;
import ru.rabtra.devlogapi.mapper.ProjectMapper;
import ru.rabtra.devlogapi.mapper.UserMapper;
import ru.rabtra.devlogcommon.dto.UserProjectDto;
import ru.rabtra.devlogcommon.model.*;
import ru.rabtra.devlogapi.repository.ProjectMembersRepository;
import ru.rabtra.devlogapi.repository.ProjectRepository;
import ru.rabtra.devlogapi.repository.UserRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProjectService {
    private final ProjectRepository projectRepository;
    private final UserService userService;
    private final ProjectMembersRepository projectMembersRepository;
    private final ProjectMapper mapper;
    private final UserMapper userMapper;

    public List<UserProjectDto> findProjectsByUserId(Long userId) {
        return projectRepository.findProjectsByUserId(userId);
    }

    @Transactional
    public ProjectResponse save(ProjectRequest projectRequest, UserRequest userRequest) {
        Project project = insertProject(projectRequest);
        User user = userService.findOrCreate(userRequest);

        ProjectMembers projectMembers = ProjectMembers.builder()
                .id(new ProjectMembersKey(project.getId(), user.getId()))
                .project(project)
                .user(user)
                .role(Role.TEAMLEAD)
                .build();

        projectMembersRepository.save(projectMembers);

        return mapper.toResponse(project);
    }

    private Project findProject(Long projectId) {
        Optional<Project> project = projectRepository.findById(projectId);
        if (project.isPresent()) {
            return project.get();
        } else {
            throw new EntityNotFoundException("Project not found: " + projectId);
        }
    }

    @Transactional
    public UserResponse addDeveloper(UserRequest userRequest, Long projectId) {
        User user = userService.findOrCreate(userRequest);
        ProjectMembers projectMember = ProjectMembers.builder()
                .id(new ProjectMembersKey(projectId, user.getId()))
                .project(findProject(projectId))
                .user(user)
                .role(Role.DEVELOPER)
                .build();
        projectMembersRepository.save(projectMember);

        return userMapper.toResponse(user);
    }

    @Transactional
    public boolean kickMember(Long projectId, Long userId) {
        return projectMembersRepository.kickMember(projectId, userId) > 0;
    }

    private Project insertProject(ProjectRequest projectRequest) {
        Project entity = mapper.toEntity(projectRequest);
        entity.setToken(UUID.randomUUID().toString());
        return projectRepository.save(entity);
    }

    public List<ProjectResponse> findAll() {
        return projectRepository.findAll()
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    public ProjectResponse findById(Long projectId) {
        Optional<Project> project = projectRepository.findById(projectId);
        return project.map(mapper::toResponse)
                .orElseThrow(() -> new EntityNotFoundException("Project was not found: " +  projectId));
    }

    public Role getRoleByProjectIdAndTelegramId(Long projectId, Long telegramId) {
        return projectMembersRepository.getRoleByProjectIdAndTelegramId(projectId, telegramId);
    }
}

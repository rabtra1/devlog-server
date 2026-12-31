package ru.rabtra.devlogapi.service.impl;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.rabtra.devlogapi.mapper.ProjectMapper;
import ru.rabtra.devlogapi.mapper.UserMapper;
import ru.rabtra.devlogapi.repository.ProjectMembersRepository;
import ru.rabtra.devlogapi.repository.ProjectRepository;
import ru.rabtra.devlogapi.repository.UserRepository;
import ru.rabtra.devlogapi.service.ProjectService;
import ru.rabtra.devlogapi.service.UserService;
import ru.rabtra.devlogcommon.dto.UserProjectDto;
import ru.rabtra.devlogcommon.dto.request.ProjectRequest;
import ru.rabtra.devlogcommon.dto.request.UserRequest;
import ru.rabtra.devlogcommon.dto.response.ProjectResponse;
import ru.rabtra.devlogcommon.dto.response.UserResponse;
import ru.rabtra.devlogcommon.model.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class ProjectServiceImpl implements ProjectService {
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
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
        log.info("Save project {} with teamlead {}", project.getId(), user.getId());
        return mapper.toResponse(project);
    }

    private Project findProject(Long projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new EntityNotFoundException("Project not found: " + projectId));
    }

    public ProjectResponse findByToken(String token) {
        Project project = projectRepository.findProjectByToken(token)
                .orElseThrow(() -> new EntityNotFoundException("Project not found bu token: " + token));
        return mapper.toResponse(project);
    }

    @Transactional
    public UserResponse addDeveloper(Long userId, Long projectId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + userId));
        ProjectMembers projectMember = ProjectMembers.builder()
                .id(new ProjectMembersKey(projectId, user.getId()))
                .project(findProject(projectId))
                .user(user)
                .role(Role.DEVELOPER)
                .build();
        projectMembersRepository.save(projectMember);
        log.info("Save user {} to project {}", user.getId(), projectId);
        return userMapper.toResponse(user);
    }

    @Transactional
    public boolean kickMember(Long projectId, Long userId) {
        int kicked = projectMembersRepository.kickMember(projectId, userId);
        if (kicked > 0) {
            log.info("Kick user {} from project {}", userId, projectId);
            return true;
        } else {
            log.warn("Failed to kick user {} from project {}", userId, projectId);
            return false;
        }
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

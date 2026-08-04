package ru.rabtra.devlogapi.service;

import ru.rabtra.devlogcommon.dto.UserProjectDto;
import ru.rabtra.devlogcommon.dto.request.ProjectRequest;
import ru.rabtra.devlogcommon.dto.request.UserRequest;
import ru.rabtra.devlogcommon.dto.response.ProjectResponse;
import ru.rabtra.devlogcommon.dto.response.UserResponse;
import ru.rabtra.devlogcommon.model.Role;

import java.util.List;


public interface ProjectService {
    List<UserProjectDto> findProjectsByUserId(Long userId);
    ProjectResponse save(ProjectRequest projectRequest, UserRequest userRequest);
    UserResponse addDeveloper(Long userId, Long projectId);
    boolean kickMember(Long projectId, Long userId);
    List<ProjectResponse> findAll();
    ProjectResponse findById(Long projectId);
    Role getRoleByProjectIdAndTelegramId(Long projectId, Long telegramId);
    ProjectResponse findByToken(String token);
}

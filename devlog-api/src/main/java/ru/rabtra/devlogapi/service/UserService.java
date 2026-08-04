package ru.rabtra.devlogapi.service;

import ru.rabtra.devlogcommon.dto.ProjectMemberDto;
import ru.rabtra.devlogcommon.dto.request.UserRequest;
import ru.rabtra.devlogcommon.dto.response.UserResponse;
import ru.rabtra.devlogcommon.model.User;

import java.util.List;

public interface UserService {
    UserResponse save(UserRequest userRequest);
    UserResponse findById(Long id);
    User findOrCreate(UserRequest userRequest);
    UserResponse findByTelegramId(Long telegramId);
    List<ProjectMemberDto> findProjectMembers(Long projectId);
    boolean deleteById(Long id);
    List<UserResponse> findAll();
    boolean checkIfUserIsDeveloper(Long userId);
    Long findProjectTeamlead(String projectToken);
}

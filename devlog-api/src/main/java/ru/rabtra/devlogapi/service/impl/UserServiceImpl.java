package ru.rabtra.devlogapi.service.impl;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.rabtra.devlogapi.mapper.UserMapper;
import ru.rabtra.devlogapi.repository.ProjectMembersRepository;
import ru.rabtra.devlogapi.repository.UserRepository;
import ru.rabtra.devlogapi.service.UserService;
import ru.rabtra.devlogcommon.dto.ProjectMemberDto;
import ru.rabtra.devlogcommon.dto.request.UserRequest;
import ru.rabtra.devlogcommon.dto.response.UserResponse;
import ru.rabtra.devlogcommon.model.Role;
import ru.rabtra.devlogcommon.model.User;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final ProjectMembersRepository projectMembersRepository;

    @Transactional
    public UserResponse save(UserRequest userRequest) {
        User user = userRepository.save(userMapper.toEntity(userRequest));
        log.info("Saved a new user: {}", user);
        return userMapper.toResponse(user);
    }

    public UserResponse findById(Long id) {
        return userRepository.findById(id)
                .map(userMapper::toResponse)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + id));
    }

    @Transactional
    public User findOrCreate(UserRequest userRequest) {
        return userRepository.findByTelegramId(userRequest.getTelegramId())
                .orElseGet(
                        () -> userRepository.save(userMapper.toEntity(userRequest))
                );
    }

    public UserResponse findByTelegramId(Long telegramId) {
        Optional<User> user = userRepository.findByTelegramId(telegramId);
        return user.map(userMapper::toResponse)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + telegramId));
    }

    public List<ProjectMemberDto> findProjectMembers(Long projectId) {
        return userRepository.findProjectMembersByProjectId(projectId);
    }

    @Transactional
    public boolean deleteById(Long id) {
        return userRepository.deleteUserById(id) > 0;
    }

    public List<UserResponse> findAll() {
        return userRepository.findAll()
                .stream()
                .map(userMapper::toResponse)
                .toList();
    }

    public boolean checkIfUserIsDeveloper(Long userId) {
        List<Role> roles = projectMembersRepository.getRolesByUserId(userId);

        /**
         * If user exists, and he has no roles than he is a developer,
         * because if he'd be a teamlead he would have at least one project with TEAMLEAD role,
         * because registration of teamlead goes with creating a project immediately
         */
        if (roles.isEmpty()) {
            return true;
        }

        return roles.stream().allMatch(role -> role == Role.DEVELOPER);
    }

    public Long findProjectTeamlead(String token) {
        return userRepository.findProjectTeamlead(token)
                .orElseThrow(() -> new EntityNotFoundException("Teamlead not found by token: " + token));
    }

}

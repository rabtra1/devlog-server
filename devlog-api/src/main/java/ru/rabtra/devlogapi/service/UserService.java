package ru.rabtra.devlogapi.service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.rabtra.devlogcommon.dto.request.UserRequest;
import ru.rabtra.devlogcommon.dto.response.UserResponse;
import ru.rabtra.devlogapi.mapper.UserMapper;
import ru.rabtra.devlogcommon.dto.ProjectMemberDto;
import ru.rabtra.devlogcommon.model.User;
import ru.rabtra.devlogapi.repository.UserRepository;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;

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

    // на будущее
    @Transactional
    public UserResponse update(Long id, UserRequest userRequest) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + id));
        user.setName(userRequest.getName());
        user.setTelegramId(userRequest.getTelegramId());
        user.setTelegramChatId(userRequest.getTelegramChatId());
        return userMapper.toResponse(userRepository.save(user));
    }
}

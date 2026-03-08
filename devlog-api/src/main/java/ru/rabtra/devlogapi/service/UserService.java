package ru.rabtra.devlogapi.service;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.rabtra.devlogapi.dto.request.UserRequest;
import ru.rabtra.devlogapi.dto.response.UserResponse;
import ru.rabtra.devlogapi.mapper.UserMapper;
import ru.rabtra.devlogcommon.model.User;
import ru.rabtra.devlogcommon.repository.UserRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Autowired
    public UserService(UserRepository userRepository, UserMapper userMapper) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
    }

    public UserResponse findById(Long id) {
        return userRepository.findById(id)
                .map(userMapper::toResponse)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + id));
    }

    public UserResponse findByTelegramId(Long telegramId) {
        Optional<User> user = userRepository.findByTelegramId(telegramId);
        return user.map(userMapper::toResponse)
                .orElseThrow(()  -> new EntityNotFoundException("User not found: " + telegramId));
    }

    public UserResponse save(UserRequest userRequest) {
        User user = userRepository.save(userMapper.toEntity(userRequest));
        return userMapper.toResponse(user);
    }

    public void deleteById(Long id) {
        userRepository.deleteById(id);
    }

    public List<UserResponse> findAll() {
        List<User> users = userRepository.findAll();
        List<UserResponse> userResponseList = new ArrayList<>();
        users.forEach(usr -> userResponseList.add(userMapper.toResponse(usr)));
        return userResponseList;
    }

    public UserResponse update(Long id, UserRequest userRequest) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + id));
        user.setName(userRequest.getName());
        user.setTelegramId(userRequest.getTelegramId());
        return userMapper.toResponse(userRepository.save(user));
    }
}

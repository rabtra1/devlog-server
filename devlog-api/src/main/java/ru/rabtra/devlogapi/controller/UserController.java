package ru.rabtra.devlogapi.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.rabtra.devlogcommon.dto.response.UserResponse;
import ru.rabtra.devlogapi.service.ProjectService;
import ru.rabtra.devlogapi.service.UserService;
import ru.rabtra.devlogcommon.dto.UserProjectDto;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final ProjectService projectService;

    @GetMapping
    public ResponseEntity<List<UserResponse>> getUsers() {
        return ResponseEntity.ok(userService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUser(@PathVariable Long id){
        return ResponseEntity.ok(userService.findById(id));
    }

    @GetMapping("/telegram/{telegramId}")
    public ResponseEntity<UserResponse> getUserByTelegramId(@PathVariable Long telegramId){
        return ResponseEntity.ok(userService.findByTelegramId(telegramId));
    }

    @GetMapping("/{id}/projects")
    public ResponseEntity<List<UserProjectDto>> getUserProjects(@PathVariable Long id) {
        return ResponseEntity.ok(projectService.findProjectsByUserId(id));
    }
}

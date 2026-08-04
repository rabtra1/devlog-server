package ru.rabtra.devlogapi.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.rabtra.devlogapi.service.ProjectService;
import ru.rabtra.devlogapi.service.UserService;
import ru.rabtra.devlogcommon.dto.UserProjectDto;
import ru.rabtra.devlogcommon.dto.request.UserRequest;
import ru.rabtra.devlogcommon.dto.response.UserResponse;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final ProjectService projectService;

    @PostMapping
    public ResponseEntity<UserResponse> save(@RequestBody @Valid UserRequest userRequest) {
        return ResponseEntity.ok(userService.save(userRequest));
    }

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

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{userId}/isDev")
    public ResponseEntity<Boolean> checkIfUserIsDeveloper(@PathVariable Long userId) {
        return ResponseEntity.ok(userService.checkIfUserIsDeveloper(userId));
    }

    @GetMapping("/{projectToken}/teamlead")
    public ResponseEntity<Long> getTeamleadChatIdByProjectToken(@PathVariable String projectToken) {
        return ResponseEntity.ok(userService.findProjectTeamlead(projectToken));
    }
}

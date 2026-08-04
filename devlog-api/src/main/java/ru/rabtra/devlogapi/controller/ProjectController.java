package ru.rabtra.devlogapi.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.rabtra.devlogapi.service.ProjectService;
import ru.rabtra.devlogapi.service.UserService;
import ru.rabtra.devlogcommon.dto.ProjectMemberDto;
import ru.rabtra.devlogcommon.dto.request.CreateProjectRequest;
import ru.rabtra.devlogcommon.dto.response.ProjectResponse;
import ru.rabtra.devlogcommon.dto.response.UserResponse;
import ru.rabtra.devlogcommon.model.Role;

import java.util.List;

@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
public class ProjectController {
    private final ProjectService projectService;
    private final UserService userService;

    @PostMapping
    public ResponseEntity<ProjectResponse> create(
            @RequestBody @Valid CreateProjectRequest request
            ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(projectService.save(request.getProjectRequest(), request.getUserRequest()));
    }

    @PostMapping("/user/{userId}/project/{projectId}/members")
    public ResponseEntity<UserResponse> addDeveloper(
            @PathVariable Long userId,
            @PathVariable Long projectId
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(projectService.addDeveloper(userId, projectId));
    }

    @DeleteMapping("/{id}/members/{userId}")
    public ResponseEntity<Boolean> kickMember(@PathVariable Long id, @PathVariable Long userId) {
        boolean isKicked = projectService.kickMember(id, userId);
        return ResponseEntity.ok(isKicked);
    }

    @GetMapping("/token")
    public ResponseEntity<ProjectResponse> findByToken(@RequestParam("projectToken") String projectToken) {
        return ResponseEntity.ok(projectService.findByToken(projectToken));
    }



    @GetMapping
    public ResponseEntity<List<ProjectResponse>> getProjects() {
        return ResponseEntity.ok(projectService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProjectResponse> getProject(@PathVariable Long id) {
        return ResponseEntity.ok(projectService.findById(id));
    }

    @GetMapping("/{id}/members")
    public ResponseEntity<List<ProjectMemberDto>> getMembers(@PathVariable Long id) {
        return ResponseEntity.ok(userService.findProjectMembers(id));
    }

    @GetMapping("/{id}/members/{telegramId}/role")
    public ResponseEntity<Role> getRole(@PathVariable Long id, @PathVariable Long telegramId) {
        return ResponseEntity.ok(projectService.getRoleByProjectIdAndTelegramId(id, telegramId));
    }
}

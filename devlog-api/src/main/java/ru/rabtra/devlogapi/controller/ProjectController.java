package ru.rabtra.devlogapi.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.rabtra.devlogapi.dto.request.ProjectRequest;
import ru.rabtra.devlogapi.dto.response.ProjectResponse;
import ru.rabtra.devlogapi.service.ProjectService;

import java.util.List;

@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
public class ProjectController {
    private final ProjectService projectService;

    @PostMapping
    public ResponseEntity<ProjectResponse> create(@RequestBody ProjectRequest projectRequest) {
        return ResponseEntity.ok(projectService.save(projectRequest));
    }

    @GetMapping
    public ResponseEntity<List<ProjectResponse>> getProjects() {
        return ResponseEntity.ok(projectService.findAll());
    }
}

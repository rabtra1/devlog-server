package ru.rabtra.devlogcommon.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import ru.rabtra.model.*;
import ru.rabtra.repository.ProjectMembersRepository;
import ru.rabtra.repository.ProjectRepository;
import ru.rabtra.repository.UserRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
public class ProjectMembersRepositoryTest {

    @Autowired
    private ProjectMembersRepository projectMembersRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProjectRepository projectRepository;

    private User savedUser() {
        return userRepository.save(
                User.builder()
                .telegramId(3721621731L)
                .name("rabtra")
                .build()
        );
    }

    private Project savedProject() {
        return projectRepository.save(
                Project.builder()
                .name("DevLog")
                .token("some_unique_token")
                .build()
        );
    }

    private ProjectMembers buildProjectMembers(User user,  Project project, Role role) {
        ProjectMembersKey key = new  ProjectMembersKey(user.getId(), project.getId());

        return ProjectMembers.builder()
                .id(key)
                .user(user)
                .project(project)
                .role(role)
                .build();
    }

    @Test
    void saveAndDeleteTest() {
        ProjectMembers member = buildProjectMembers(savedUser(), savedProject(), Role.DEVELOPER);

        ProjectMembers saved = projectMembersRepository.save(member);
        assertNotNull(saved);
        assertEquals(Role.DEVELOPER, saved.getRole());

        projectMembersRepository.delete(member);
        Optional<ProjectMembers> byId = projectMembersRepository.findById(saved.getId());
        assertTrue(byId.isEmpty());
    }

    @Test
    void findByIdTest() {
        User user = savedUser();
        Project project = savedProject();
        ProjectMembers member = buildProjectMembers(user, project, Role.TEAMLEAD);

        ProjectMembers saved = projectMembersRepository.save(member);
        assertNotNull(saved);
        assertEquals(Role.TEAMLEAD, saved.getRole());

        ProjectMembersKey key = new ProjectMembersKey(user.getId(), project.getId());
        Optional<ProjectMembers> byId = projectMembersRepository.findById(key);
        assertTrue(byId.isPresent());
        assertEquals(Role.TEAMLEAD, byId.get().getRole());
    }

    @Test
    void updateRoleTest() {
        ProjectMembers member = buildProjectMembers(savedUser(), savedProject(), Role.DEVELOPER);

        ProjectMembers saved = projectMembersRepository.save(member);
        saved.setRole(Role.TEAMLEAD);
        ProjectMembers updated = projectMembersRepository.save(saved);

        assertEquals(Role.TEAMLEAD, updated.getRole());
    }
}

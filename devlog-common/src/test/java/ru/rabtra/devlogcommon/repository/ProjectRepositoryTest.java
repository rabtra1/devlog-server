package ru.rabtra.devlogcommon.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import ru.rabtra.model.Project;
import ru.rabtra.repository.ProjectRepository;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
public class ProjectRepositoryTest {

    @Autowired
    private ProjectRepository projectRepository;

    private Project buildProject() {
        Project project = new Project();
        project.setName("DevLog");
        project.setToken("secret-token-123");
        project.setCreatedAt(LocalDateTime.now());
        return project;
    }

    @Test
    void saveAndDeleteProjectTest() {
        Project project = buildProject();

        Project saved = projectRepository.save(project);
        assertNotNull(saved);
        assertNotNull(saved.getId());
        assertEquals(project.getName(), saved.getName());
        assertEquals(project.getToken(), saved.getToken());

        projectRepository.delete(saved);
        Optional<Project> deleted = projectRepository.findById(saved.getId());
        assertTrue(deleted.isEmpty());
    }

    @Test
    void findByIdTest() {
        Project project = buildProject();

        Project saved = projectRepository.save(project);
        assertNotNull(saved);

        Optional<Project> found = projectRepository.findById(saved.getId());
        assertTrue(found.isPresent());
        assertEquals(saved.getId(), found.get().getId());
        assertEquals(saved.getName(), found.get().getName());
    }

    @Test
    void findByTokenTest() {
        Project project = buildProject();

        Project saved = projectRepository.save(project);
        assertNotNull(saved);

        Optional<Project> found = projectRepository.findByToken(saved.getToken());
        assertTrue(found.isPresent());
        assertEquals(saved.getToken(), found.get().getToken());
    }

    @Test
    void findByTokenWhenNotFoundTest() {
        Optional<Project> found = projectRepository.findByToken("nothing here");
        assertTrue(found.isEmpty());
    }

    @Test
    void updateProjectTest() {
        Project project = buildProject();

        Project saved = projectRepository.save(project);
        assertNotNull(saved);

        saved.setName("UpdatedName");
        saved.setToken("updated-token-456");
        Project updated = projectRepository.save(saved);

        assertNotNull(updated);
        assertEquals(saved.getId(), updated.getId());
        assertEquals("UpdatedName", updated.getName());
        assertEquals("updated-token-456", updated.getToken());

        Optional<Project> found = projectRepository.findById(saved.getId());
        assertTrue(found.isPresent());
        assertEquals("UpdatedName", found.get().getName());
        assertEquals("updated-token-456", found.get().getToken());
    }
}
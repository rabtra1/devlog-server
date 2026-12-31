package ru.rabtra.devlogapi.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.rabtra.devlogcommon.dto.UserProjectDto;
import ru.rabtra.devlogcommon.model.Project;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {
    Optional<Project> findByToken(String token);

    @Query(
            """
            SELECT new ru.rabtra.devlogcommon.dto.UserProjectDto(p.id, p.name, pm.role)
            FROM Project p
            JOIN p.projectMembers pm
            WHERE pm.user.id = :userId
            """
    )
    List<UserProjectDto> findProjectsByUserId(@Param("userId") Long userId);

    Optional<Project> findProjectByToken(@Param("projectToken") String token);
}

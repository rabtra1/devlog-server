package ru.rabtra.devlogapi.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.rabtra.devlogcommon.dto.ProjectMemberDto;
import ru.rabtra.devlogcommon.model.User;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByTelegramId(Long telegramId);

    @Modifying
    @Query("DELETE FROM User u WHERE u.id = :id")
    int deleteUserById(@Param("id") Long id);

    @Query ("""
        SELECT new ru.rabtra.devlogcommon.dto.ProjectMemberDto(u.id, u.name, u.telegramId, pm.role)
        FROM User u
        JOIN u.projectMembers pm
        WHERE pm.project.id = :projectId
    """)
    List<ProjectMemberDto> findProjectMembersByProjectId(@Param("projectId") Long projectId);

    @Query(
            """
            SELECT u.telegramChatId
            FROM User u
            JOIN u.projectMembers pm
            JOIN pm.project p
            WHERE p.token = :projectToken
                AND pm.role = 'TEAMLEAD'
            """
    )
    Optional<Long> findProjectTeamlead(@Param("projectToken") String projectToken);
}

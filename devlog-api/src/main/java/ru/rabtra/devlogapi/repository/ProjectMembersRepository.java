package ru.rabtra.devlogapi.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.rabtra.devlogcommon.model.ProjectMembers;
import ru.rabtra.devlogcommon.model.ProjectMembersKey;
import ru.rabtra.devlogcommon.model.Role;

import java.util.List;

@Repository
public interface ProjectMembersRepository extends JpaRepository<ProjectMembers, ProjectMembersKey> {
    @Query(
            """
            SELECT pm.role
            FROM ProjectMembers pm
            JOIN pm.user u
            JOIN pm.project p
            WHERE p.id = :projectId AND u.telegramId = :telegramId
            """
    )
    Role getRoleByProjectIdAndTelegramId(@Param("projectId") Long projectId, @Param("telegramId") Long telegramId);

    @Query(
            """
            SELECT pm.role
            FROM ProjectMembers pm
            JOIN pm.user u
            WHERE pm.user.id = :userId
            """
    )
    List<Role> getRolesByUserId(@Param("userId") Long userId);

    @Modifying
    @Query("DELETE FROM ProjectMembers pm WHERE pm.user.id = :userId AND pm.project.id = :projectId")
    int kickMember(@Param("projectId") Long projectId, @Param("userId") Long userId);
}

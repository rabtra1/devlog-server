package ru.rabtra.devlogcommon.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.rabtra.devlogcommon.model.ProjectMembers;
import ru.rabtra.devlogcommon.model.ProjectMembersKey;

@Repository
public interface ProjectMembersRepository extends JpaRepository<ProjectMembers, ProjectMembersKey> {
}

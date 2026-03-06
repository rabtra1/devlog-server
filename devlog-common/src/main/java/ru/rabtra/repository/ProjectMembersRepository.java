package ru.rabtra.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.rabtra.model.ProjectMembers;
import ru.rabtra.model.ProjectMembersKey;

@Repository
public interface ProjectMembersRepository extends JpaRepository<ProjectMembers, ProjectMembersKey> {
}

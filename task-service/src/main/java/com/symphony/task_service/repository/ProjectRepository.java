package com.symphony.task_service.repository;

import com.symphony.task_service.model.Project;
import com.symphony.task_service.model.ProjectStatus;
import feign.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {
    List<Project> findByTeamId(Long teamId);
    List<Project> findByTeamIdIn(List<Long> teamIds);
    List<Project> findByCreatedBy(Long createdBy);
    List<Project> findByTeamIdAndStatus(Long teamId, ProjectStatus status);

    @Query("SELECT p FROM Project p LEFT JOIN FETCH p.tasks WHERE p.id = :id")
    Optional<Project> findByIdWithTasks(@Param("id") Long id);

    default List<Project> findActiveProjectsByTeamId(Long teamId) {
        return findByTeamIdAndStatus(teamId, ProjectStatus.ACTIVE);
    }

    boolean existsByIdAndTeamId(Long id, Long teamId);
    List<Project> findByStatus(ProjectStatus status);
}

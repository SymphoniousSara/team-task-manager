package com.symphony.task_service.repository;

import com.symphony.task_service.model.Priority;
import com.symphony.task_service.model.ProjectStatus;
import com.symphony.task_service.model.Task;
import com.symphony.task_service.model.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByProjectId(Long projectId);

    List<Task> findByAssigneeId(Long assigneeId);

    List<Task> findByCreatedBy(Long createdBy);

    List<Task> findByProjectIdAndStatus(Long projectId, TaskStatus status);

    List<Task> findByAssigneeIdAndStatus(Long assigneeId, TaskStatus status);

    List<Task> findByPriority(Priority priority);

    List<Task> findByDueDateBefore(LocalDateTime date);

    @Query("SELECT t FROM Task t LEFT JOIN FETCH t.comments WHERE t.id = :id")
    Optional<Task> findByIdWithComments(@Param("id") Long id);

    List<Task> findByProjectIdAndAssigneeIdIsNull(Long projectId);

    long countByProjectIdAndStatus(Long projectId, TaskStatus status);

    @Query("SELECT t FROM Task t WHERE t.assigneeId = :assigneeId " +
            "AND t.priority IN ('HIGH', 'URGENT') " +
            "AND t.status != 'DONE' " +
            "ORDER BY t.priority DESC, t.dueDate ASC")
    List<Task> findHighPriorityTasksByAssignee(@Param("assigneeId") Long assigneeId);

    @Query("SELECT t FROM Task t WHERE t.dueDate < :currentDate AND t.status != 'DONE'")
    List<Task> findOverdueTasks(@Param("currentDate") LocalDate currentDate);
}

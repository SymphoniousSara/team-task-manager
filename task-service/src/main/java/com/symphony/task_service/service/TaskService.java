package com.symphony.task_service.service;

import com.symphony.task_service.client.UserServiceClient;
import com.symphony.task_service.dto.mapper.TaskMapper;
import com.symphony.task_service.dto.reponse.TaskDTO;
import com.symphony.task_service.dto.reponse.UserDTO;
import com.symphony.task_service.dto.request.CreateTaskRequest;
import com.symphony.task_service.dto.request.UpdateTaskRequest;
import com.symphony.task_service.exception.InvalidStatusTransitionException;
import com.symphony.task_service.exception.ProjectNotFoundException;
import com.symphony.task_service.exception.TaskNotFoundException;
import com.symphony.task_service.exception.UnauthorizedException;
import com.symphony.task_service.model.Project;
import com.symphony.task_service.model.Task;
import com.symphony.task_service.model.TaskStatus;
import com.symphony.task_service.repository.ProjectRepository;
import com.symphony.task_service.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class TaskService {
    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final TaskMapper taskMapper;
    private final UserServiceClient userServiceClient;

    private TaskDTO enrichTaskWithUserInfo(Task task) {
        UserDTO creator = userServiceClient.getUser(task.getCreatedBy());
        UserDTO assignee = task.getAssigneeId() != null
                ? userServiceClient.getUser(task.getAssigneeId())
                : null;

        return taskMapper.toDTO(task, assignee, creator);
    }

    public TaskDTO createTask(CreateTaskRequest request, Long currentUserId) {
        log.info("Creating task {} in project {} by user {}.", request.getTitle(), request.getProjectId(), currentUserId);

        // Verify that project actually exists
        Project project = projectRepository.findById(request.getProjectId())
                .orElseThrow(() -> new ProjectNotFoundException(request.getProjectId()));

        // Verify user is team member
        Boolean isMember = userServiceClient.isTeamMember(project.getTeamId(), currentUserId);
        if (!isMember) {
            throw new UnauthorizedException("Only team members can create tasks.");
        }

        // If assignee is specified, verify they're also a team member
        if (request.getAssigneeId() != null) {
            Boolean assigneeIsMember = userServiceClient.isTeamMember(
                    project.getTeamId(),
                    request.getAssigneeId()
            );
            if (!assigneeIsMember) {
                throw new UnauthorizedException("Assignee must be a member of the team");
            }
        }

        Task task = taskMapper.toEntity(request, currentUserId);
        task.setProject(project);

        Task savedTask = taskRepository.save(task);
        return enrichTaskWithUserInfo(savedTask);
    }

    public TaskDTO getTask(Long taskId) {
        log.info("Fetching task {}", taskId);

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new TaskNotFoundException(taskId));

        return enrichTaskWithUserInfo(task);
    }

    public List<TaskDTO> getTasksByProject(Long projectId) {
        log.info("Fetching tasks by project {}", projectId);

        projectRepository.findById(projectId)
                .orElseThrow(() -> new ProjectNotFoundException(projectId));

        List<Task> tasks = taskRepository.findByProjectId(projectId);

        return tasks.stream()
                .map(taskMapper::toDTO)
                .collect(Collectors.toList());
    }

    public List<TaskDTO> getTasksByAssignee(Long assigneeId) {
        log.info("Fetching tasks by assignee {}", assigneeId);
        List<Task> tasks = taskRepository.findByAssigneeId(assigneeId);

        return tasks.stream()
                .map(taskMapper::toDTO)
                .collect(Collectors.toList());
    }

    public List<TaskDTO> getTasksByAssigneeAndStatus(Long assigneeId, TaskStatus status) {
        log.info("Fetching tasks by assignee {} and status {}", assigneeId, status);
        List<Task> tasks = taskRepository.findByAssigneeIdAndStatus(assigneeId, status);

        return tasks.stream()
                .map(taskMapper::toDTO)
                .collect(Collectors.toList());
    }

    public List<TaskDTO> getOverdueTasks() {
        log.info("Fetching overdue tasks");
        List<Task> tasks = taskRepository.findOverdueTasks(LocalDate.now());
        return tasks.stream()
                .map(taskMapper::toDTO)
                .collect(Collectors.toList());
    }

    public List<TaskDTO> getHighPriorityTasks(Long assigneeId) {
        log.info("Fetching high priority tasks for user {}", assigneeId);
        List<Task> tasks = taskRepository.findHighPriorityTasksByAssignee(assigneeId);
        return tasks.stream()
                .map(taskMapper::toDTO)
                .collect(Collectors.toList());
    }

    public TaskDTO updateTask(UpdateTaskRequest request, Long taskId, Long currentUserId) {
        log.info("Updating task {} by user {}", taskId, currentUserId);

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new TaskNotFoundException(taskId));

        // ✅ FIX: Get teamId from project, not from assigneeId
        Long teamId = task.getProject().getTeamId();

        // Verify user is team member
        Boolean isMember = userServiceClient.isTeamMember(teamId, currentUserId);
        if (!isMember) {
            throw new UnauthorizedException("Only team members can update tasks.");
        }

        // ✅ FIX: If changing assignee, verify new assignee is team member
        if (request.getAssigneeId() != null && !request.getAssigneeId().equals(task.getAssigneeId())) {
            Boolean assigneeIsMember = userServiceClient.isTeamMember(
                    teamId,
                    request.getAssigneeId()
            );
            if (!assigneeIsMember) {
                throw new UnauthorizedException("Assignee must be a member of the team");
            }
        }

        // Business rule: cannot move to IN_PROGRESS without assignee
        if (request.getStatus() == TaskStatus.IN_PROGRESS) {
            Long newAssigneeId = request.getAssigneeId() != null ? request.getAssigneeId() : task.getAssigneeId();
            if (newAssigneeId == null) {
                throw new UnauthorizedException("Cannot move task to IN_PROGRESS without an assignee");
            }
        }

        taskMapper.updateEntity(request, task);

        Task updated = taskRepository.save(task);
        return enrichTaskWithUserInfo(updated);
    }

    @Transactional
    public TaskDTO updateTaskStatus(Long taskId, TaskStatus newStatus, Long currentUserId) {
        log.info("Changing status of task {} to {} by user {}", taskId, newStatus, currentUserId);

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new TaskNotFoundException(taskId));

        // ✅ Verify user is team member
        Boolean isMember = userServiceClient.isTeamMember(
                task.getProject().getTeamId(),
                currentUserId
        );
        if (!isMember) {
            throw new UnauthorizedException("You must be a team member to update this task");
        }

        // Validate status transition
        validateStatusTransition(task.getStatus(), newStatus);

        // Business rule: IN_PROGRESS tasks must have assignee
        if (newStatus == TaskStatus.IN_PROGRESS && task.getAssigneeId() == null) {
            throw new UnauthorizedException("Cannot move task to IN_PROGRESS without an assignee");
        }

        task.setStatus(newStatus);

        Task updated = taskRepository.save(task);
        return enrichTaskWithUserInfo(updated);
    }

    @Transactional
    public TaskDTO assignTask(Long taskId, Long assigneeId, Long currentUserId) {
        log.info("Assigning task {} to user {} by user {}", taskId, assigneeId, currentUserId);

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new TaskNotFoundException(taskId));

        // Verify current user is team member
        Boolean isMember = userServiceClient.isTeamMember(
                task.getProject().getTeamId(),
                currentUserId
        );
        if (!isMember) {
            throw new UnauthorizedException("You must be a team member to assign this task");
        }

        // Verify assignee is team member
        Boolean assigneeIsMember = userServiceClient.isTeamMember(
                task.getProject().getTeamId(),
                assigneeId
        );
        if (!assigneeIsMember) {
            throw new UnauthorizedException("Assignee must be a member of the team");
        }

        task.setAssigneeId(assigneeId);

        Task updated = taskRepository.save(task);
        return enrichTaskWithUserInfo(updated);
    }

    @Transactional
    public TaskDTO unassignTask(Long taskId, Long currentUserId) {
        log.info("Unassigning task {} by user {}", taskId, currentUserId);

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new TaskNotFoundException(taskId));

        // Verify user is team member
        Boolean isMember = userServiceClient.isTeamMember(
                task.getProject().getTeamId(),
                currentUserId
        );
        if (!isMember) {
            throw new UnauthorizedException("You must be a team member to unassign this task");
        }

        // Cannot unassign if task is IN_PROGRESS
        if (task.getStatus() == TaskStatus.IN_PROGRESS) {
            throw new UnauthorizedException("Cannot unassign task that is IN_PROGRESS. Change status first.");
        }

        task.setAssigneeId(null);

        Task updated = taskRepository.save(task);
        return enrichTaskWithUserInfo(updated);
    }

    @Transactional
    public void deleteTask(Long taskId, Long currentUserId) {
        log.info("Deleting task {} by user {}", taskId, currentUserId);

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new TaskNotFoundException(taskId));

        // Only task creator or project creator can delete
        if (!task.getCreatedBy().equals(currentUserId) &&
                !task.getProject().getCreatedBy().equals(currentUserId)) {
            throw new UnauthorizedException("Only the task creator or project owner can delete this task");
        }

        taskRepository.delete(task);
        log.info("Task {} deleted successfully", taskId);
    }

    private void validateStatusTransition(TaskStatus from, TaskStatus to) {
        if (from == to) {
            return; // Same status is fine
        }

        boolean valid = switch (from) {
            case TODO -> to == TaskStatus.IN_PROGRESS;
            case IN_PROGRESS -> to == TaskStatus.REVIEW || to == TaskStatus.TODO;
            case REVIEW -> to == TaskStatus.DONE || to == TaskStatus.IN_PROGRESS;
            case DONE -> to == TaskStatus.REVIEW;
        };

        if (!valid) {
            throw new InvalidStatusTransitionException(from, to);
        }
    }

    public TaskDTO getTaskWithComments(Long taskId) {
        log.info("Fetching task {} with comments", taskId);

        Task task = taskRepository.findByIdWithComments(taskId)
                .orElseThrow(() -> new TaskNotFoundException(taskId));

        return enrichTaskWithUserInfo(task);
    }

    public List<TaskDTO> getTasksByProjectAndStatus(Long projectId, TaskStatus taskStatus) {
        log.info("Fetching tasks by project {} and status {}", projectId, taskStatus);

        List<Task> tasks = taskRepository.findByProjectIdAndStatus(projectId, taskStatus);

        return tasks.stream()
                .map(this::enrichTaskWithUserInfo)
                .collect(Collectors.toList());
    }
}
package com.symphony.task_service.controller;

import com.symphony.task_service.dto.reponse.TaskDTO;
import com.symphony.task_service.dto.request.CreateTaskRequest;
import com.symphony.task_service.dto.request.UpdateTaskRequest;
import com.symphony.task_service.model.TaskStatus;
import com.symphony.task_service.service.TaskService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
@Slf4j
public class TaskController {
    private final TaskService taskService;

    @PostMapping
    public ResponseEntity<TaskDTO> createTask(
            @Valid @RequestBody CreateTaskRequest createTaskRequest,
            HttpServletRequest httpRequest) {
        Long currentUserId = (Long) httpRequest.getAttribute("X-User-Id");
        log.info("Received request to create task {}", createTaskRequest);
        TaskDTO createdTask = taskService.createTask(createTaskRequest, currentUserId);
        return ResponseEntity.ok(createdTask);
    }

    @GetMapping("{id}")
    public ResponseEntity<TaskDTO> getTask(
            @PathVariable Long id
    ) {
        log.info("REST request to get task {}", id);
        TaskDTO task = taskService.getTask(id);
        return ResponseEntity.ok(task);
    }

    @GetMapping("/{id}/with-comments")
    public ResponseEntity<TaskDTO> getTaskWithComments(
            @PathVariable Long id
    ) {
        log.info("REST request to get task with comments {}", id);
        TaskDTO taskWithComments = taskService.getTaskWithComments(id);
        return ResponseEntity.ok(taskWithComments);
    }

    // /api/tasks?projectId={id}
    @GetMapping
    public ResponseEntity<List<TaskDTO>> getTasksByProject(
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) Long assigneeId,
            @RequestParam(required = false) TaskStatus taskStatus) {

        // Plain project tasks
        if (projectId != null && taskStatus == null) {
            log.info("REST request to get all tasks for project {}", projectId);
            List<TaskDTO> projectTasks = taskService.getTasksByProject(projectId);
            return ResponseEntity.ok(projectTasks);
        }

        // Project + Status
        if (projectId != null && taskStatus != null) {
            log.info("REST request to get {} tasks for project {}: ", taskStatus, projectId);
            List<TaskDTO> tasksByStatus = taskService.getTasksByProjectAndStatus(projectId, taskStatus);
            return ResponseEntity.ok(tasksByStatus);
        }

        if (assigneeId != null && taskStatus == null) {
            log.info("REST request to get tasks for assignee {}", assigneeId);
            List<TaskDTO> tasksByAssignee = taskService.getTasksByAssignee(assigneeId);
            return ResponseEntity.ok(tasksByAssignee);
        }

        if (assigneeId != null && taskStatus != null) {
            log.info("REST request to get {} tasks for assignee {}", taskStatus, assigneeId);
            List<TaskDTO> tasksByAssigneeAndStatus = taskService.getTasksByAssigneeAndStatus(assigneeId, taskStatus);
            return ResponseEntity.ok(tasksByAssigneeAndStatus);
        }

        return ResponseEntity.badRequest().build();

    }

    @GetMapping("/my-tasks")
    public ResponseEntity<List<TaskDTO>> getMyTasks(
            HttpServletRequest httpRequest,
            @RequestParam(required = false) TaskStatus status) {

        Long currentUserId = (Long) httpRequest.getAttribute("X-User-Id");

        if (status != null) {
            log.info("REST request to get my {} tasks", status);
            List<TaskDTO> tasks = taskService.getTasksByAssigneeAndStatus(currentUserId, status);
            return ResponseEntity.ok(tasks);
        }

        log.info("REST request to get my tasks");
        List<TaskDTO> tasks = taskService.getTasksByAssignee(currentUserId);
        return ResponseEntity.ok(tasks);
    }

    @GetMapping("/high-priority")
    public ResponseEntity<List<TaskDTO>> getHighPriorityTasks(
            HttpServletRequest httpRequest) {

        Long currentUserId = (Long) httpRequest.getAttribute("X-User-Id");
        log.info("REST request to get high priority tasks");
        List<TaskDTO> tasks = taskService.getHighPriorityTasks(currentUserId);
        return ResponseEntity.ok(tasks);
    }

    @GetMapping("/overdue")
    public ResponseEntity<List<TaskDTO>> getOverdueTasks() {
        log.info("REST request to get overdue tasks");
        List<TaskDTO> tasks = taskService.getOverdueTasks();
        return ResponseEntity.ok(tasks);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TaskDTO> updateTask(
            @PathVariable Long id,
            @Valid @RequestBody UpdateTaskRequest request,
            HttpServletRequest httpRequest) {

        Long currentUserId = (Long) httpRequest.getAttribute("X-User-Id");
        log.info("REST request to update task: {}", id);
        TaskDTO updated = taskService.updateTask(request, id, currentUserId);
        return ResponseEntity.ok(updated);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<TaskDTO> updateTaskStatus(
            @PathVariable Long id,
            @RequestParam TaskStatus status,
            HttpServletRequest httpRequest) {

        Long currentUserId = (Long) httpRequest.getAttribute("X-User-Id");
        log.info("REST request to update task {} status to {}", id, status);
        TaskDTO updated = taskService.updateTaskStatus(id, status, currentUserId);
        return ResponseEntity.ok(updated);
    }

    @PatchMapping("/{id}/assign")
    public ResponseEntity<TaskDTO> assignTask(
            @PathVariable Long id,
            @RequestParam Long assigneeId,
            HttpServletRequest httpRequest) {

        Long currentUserId = (Long) httpRequest.getAttribute("X-User-Id");
        log.info("REST request to assign task {} to user {}", id, assigneeId);
        TaskDTO updated = taskService.assignTask(id, assigneeId, currentUserId);
        return ResponseEntity.ok(updated);
    }

    @PatchMapping("/{id}/unassign")
    public ResponseEntity<TaskDTO> unassignTask(
            @PathVariable Long id,
            HttpServletRequest httpRequest) {

        Long currentUserId = (Long) httpRequest.getAttribute("X-User-Id");
        log.info("REST request to unassign task {}", id);
        TaskDTO updated = taskService.unassignTask(id, currentUserId);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(
            @PathVariable Long id,
            HttpServletRequest httpRequest) {

        Long currentUserId = (Long) httpRequest.getAttribute("X-User-Id");
        log.info("REST request to delete task: {}", id);
        taskService.deleteTask(id, currentUserId);
        return ResponseEntity.noContent().build();
    }


}

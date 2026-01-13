package com.symphony.task_service.exception;

public class TaskNotFoundException extends ResourceNotFoundException {
    public TaskNotFoundException(Long taskId) {
        super("The task with id: " + taskId + " was not found");
    }
}

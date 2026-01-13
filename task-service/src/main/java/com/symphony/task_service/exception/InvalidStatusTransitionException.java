package com.symphony.task_service.exception;

import com.symphony.task_service.model.TaskStatus;

public class InvalidStatusTransitionException extends RuntimeException {
    public InvalidStatusTransitionException(TaskStatus from, TaskStatus to) {
        super(String.format("Invalid status transition from %s to %s", from, to));
    }
}

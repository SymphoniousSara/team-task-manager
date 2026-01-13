package com.symphony.task_service.exception;

public class CommentNotFoundException extends ResourceNotFoundException {
    public CommentNotFoundException(Long commentId) {
        super("The comment with id: " + commentId + " was not found");
    }
}

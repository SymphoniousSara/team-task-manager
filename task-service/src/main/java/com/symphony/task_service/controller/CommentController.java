package com.symphony.task_service.controller;

import com.symphony.task_service.dto.reponse.CommentDTO;
import com.symphony.task_service.dto.request.CreateCommentRequest;
import com.symphony.task_service.service.CommentService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Slf4j
public class CommentController {
    private final CommentService commentService;

    @PostMapping("/tasks/{taskId}/comments")
    public ResponseEntity<CommentDTO> createComment(
            @PathVariable Long taskId, // PathVariable extracts the value from path
            @Valid @RequestBody CreateCommentRequest createCommentRequest, // Valid triggers DTO validations
            HttpServletRequest httpRequest) {
        Long currentUserId = (Long) httpRequest.getAttribute("X-User-Id");
        log.info("REST request to add comment to task: {}", taskId);
        CommentDTO created = commentService.createComment(taskId, createCommentRequest, currentUserId);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/tasks/{taskId}/comments")
    public ResponseEntity<List<CommentDTO>> getAllComments(@PathVariable Long taskId) {
        log.info("REST request to get all comments for task: {}", taskId);
        List<CommentDTO> commentDTOList = commentService.getCommentsByTask(taskId);
        return ResponseEntity.status(HttpStatus.OK).body(commentDTOList);
    }

    @GetMapping("/tasks/{taskId}/comments/recent")
    public ResponseEntity<List<CommentDTO>> getRecentComments(@PathVariable Long taskId, @RequestParam(defaultValue = "5") int limit) {
        log.info("REST request to get recent comments for task: {}", taskId);
        List<CommentDTO> recentComments = commentService.getRecentComments(taskId, limit);
        return ResponseEntity.status(HttpStatus.OK).body(recentComments);
    }

    @GetMapping("/comments/{id}")
    public ResponseEntity<CommentDTO> getComment(@PathVariable Long id) {
        log.info("REST request to get comment by id: {}", id);
        CommentDTO comment = commentService.getComment(id);
        return ResponseEntity.status(HttpStatus.OK).body(comment);
    }

    @PutMapping("/comments/{id}")
    public ResponseEntity<CommentDTO> updateComment(@PathVariable Long id,
                                                    @Valid @RequestBody CreateCommentRequest updateCommentRequest,
                                                    HttpServletRequest httpRequest) {
        Long currentUserId = (Long) httpRequest.getAttribute("X-User-Id");
        log.info("REST request to update comment by id: {}", id);
        CommentDTO updatedComment = commentService.updateComment(id, updateCommentRequest, currentUserId);
        return ResponseEntity.status(HttpStatus.OK).body(updatedComment);
    }

    @DeleteMapping("/comments/{id}")
    public ResponseEntity<CommentDTO> deleteComment(@PathVariable Long id, HttpServletRequest httpRequest) {
        Long currentUserId = (Long) httpRequest.getAttribute("X-User-Id");
        log.info("REST request to delete comment by id: {}", id);
        commentService.deleteComment(id, currentUserId);
        return ResponseEntity.noContent().build();
    }
}

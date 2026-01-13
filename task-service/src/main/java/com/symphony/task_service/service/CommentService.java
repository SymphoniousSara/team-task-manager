package com.symphony.task_service.service;

import com.symphony.task_service.client.UserServiceClient;
import com.symphony.task_service.dto.mapper.CommentMapper;
import com.symphony.task_service.dto.request.CreateCommentRequest;
import com.symphony.task_service.dto.reponse.CommentDTO;
import com.symphony.task_service.dto.reponse.UserDTO;
import com.symphony.task_service.exception.CommentNotFoundException;
import com.symphony.task_service.exception.TaskNotFoundException;
import com.symphony.task_service.exception.UnauthorizedException;
import com.symphony.task_service.model.Comment;
import com.symphony.task_service.model.Task;
import com.symphony.task_service.repository.CommentRepository;
import com.symphony.task_service.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class CommentService {

    private final CommentRepository commentRepository;
    private final TaskRepository taskRepository;
    private final CommentMapper commentMapper;
    private final UserServiceClient userServiceClient;

    @Transactional
    public CommentDTO createComment(Long taskId, CreateCommentRequest request, Long currentUserId) {
        log.info("Adding comment to task {} by user {}", taskId, currentUserId);

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new TaskNotFoundException(taskId));

        Boolean isMember = userServiceClient.isTeamMember(
                task.getProject().getTeamId(),
                currentUserId
        );
        if (!isMember) {
            throw new UnauthorizedException("You must be a team member to comment on this task");
        }

        Comment comment = commentMapper.toEntity(request, currentUserId);
        comment.setTask(task);

        Comment savedComment = commentRepository.save(comment);

        UserDTO author = userServiceClient.getUser(currentUserId);
        return commentMapper.toDTO(savedComment, author);
    }

    public List<CommentDTO> getCommentsByTask(Long taskId) {
        log.info("Fetching comments for task {}", taskId);

        taskRepository.findById(taskId)
                .orElseThrow(() -> new TaskNotFoundException(taskId));

        List<Comment> comments = commentRepository.findByTaskIdOrderByCreatedAtAsc(taskId);

        return comments.stream()
                .map(comment -> {
                    UserDTO author = userServiceClient.getUser(comment.getUserId());
                    return commentMapper.toDTO(comment, author);
                })
                .collect(Collectors.toList());
    }

    public List<CommentDTO> getRecentComments(Long taskId, int limit) {
        log.info("Fetching {} recent comments for task {}", limit, taskId);

        taskRepository.findById(taskId)
                .orElseThrow(() -> new TaskNotFoundException(taskId));

        List<Comment> comments = commentRepository.findRecentCommentsByTaskId(taskId, limit);

        return comments.stream()
                .map(comment -> {
                    UserDTO author = userServiceClient.getUser(comment.getUserId());
                    return commentMapper.toDTO(comment, author);
                })
                .collect(Collectors.toList());
    }

    public CommentDTO getComment(Long commentId) {
        log.info("Fetching comment {}", commentId);

        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new CommentNotFoundException(commentId));

        UserDTO author = userServiceClient.getUser(comment.getUserId());
        return commentMapper.toDTO(comment, author);
    }

    @Transactional
    public CommentDTO updateComment(Long commentId, CreateCommentRequest request, Long currentUserId) {
        log.info("Updating comment {} by user {}", commentId, currentUserId);

        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new CommentNotFoundException(commentId));

        // Only author can update
        if (!comment.getUserId().equals(currentUserId)) {
            throw new UnauthorizedException("You can only update your own comments");
        }

        comment.setContent(request.getContent());

        Comment updated = commentRepository.save(comment);

        UserDTO author = userServiceClient.getUser(currentUserId);
        return commentMapper.toDTO(updated, author);
    }

    @Transactional
    public void deleteComment(Long commentId, Long currentUserId) {
        log.info("Deleting comment {} by user {}", commentId, currentUserId);

        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new CommentNotFoundException(commentId));

        // Only author or task creator can delete
        if (!comment.getUserId().equals(currentUserId) &&
                !comment.getTask().getCreatedBy().equals(currentUserId)) {
            throw new UnauthorizedException("You can only delete your own comments or comments on your tasks");
        }

        commentRepository.delete(comment);
        log.info("Comment {} deleted successfully", commentId);
    }

    public long countComments(Long taskId) {
        return commentRepository.countByTaskId(taskId);
    }
}
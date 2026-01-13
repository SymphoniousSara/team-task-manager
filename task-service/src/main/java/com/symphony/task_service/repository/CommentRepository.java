package com.symphony.task_service.repository;

import com.symphony.task_service.model.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {
    List<Comment> findByTaskIdOrderByCreatedAtAsc(Long taskId);

    List<Comment> findByUserId(Long userId);

    @Query("SELECT c FROM Comment c WHERE c.task.id = :taskId " + "ORDER BY c.createdAt DESC LIMIT :limit")
    List<Comment> findRecentCommentsByTaskId(@Param("taskId") Long taskId, @Param("limit") int limit);

    long countByTaskId(Long taskId);

    List<Comment> findByTaskIdAndCreatedAtAfter(Long taskId, LocalDateTime since);

    void deleteByTaskId(Long taskId);
}

package com.symphony.task_service.dto.reponse;

import com.symphony.task_service.model.Priority;
import com.symphony.task_service.model.TaskStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskDTO {
    private Long id;
    private Long projectId;
    private String title;
    private String description;

    private TaskStatus status;
    private Priority priority;
    private LocalDate dueDate;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private UserDTO assignee;
    private UserDTO createdBy;

    private List<CommentDTO> comments;

    // Calculated fields - might need

    private Integer commentCount;
    private Boolean isOverdue;

    public Boolean getIsOverdue() {
        if(dueDate == null || status == TaskStatus.DONE){
            return false;
        } return dueDate.isBefore(LocalDate.now());
    }

}

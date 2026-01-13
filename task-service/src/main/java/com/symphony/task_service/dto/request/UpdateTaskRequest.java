package com.symphony.task_service.dto.request;

import com.symphony.task_service.model.Priority;
import com.symphony.task_service.model.TaskStatus;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateTaskRequest {

    @Size(max = 500, message = "Title must not exceed 500 characters")
    private String title;

    @Size(max = 5000, message = "Description must not exceed 5000 characters")
    private String description;

    private Long assigneeId;  // Can assign/unassign
    private TaskStatus status;
    private Priority priority;
    private LocalDate dueDate;
}

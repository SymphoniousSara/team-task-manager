package com.symphony.task_service.dto.request;

import com.symphony.task_service.model.Priority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
public class CreateTaskRequest {
    @NotNull(message = "Project ID is required.")
    private Long projectId;

    @NotBlank(message = "Task title is required")
    @Size(max=255, message = "Title must not exceed 255 characters.")
    private String title;

    @Size(max=5000, message = "Description must NOT exceed character limit.")
    private String description;

    private Long assigneeId;
    private Priority priority;
    private LocalDate dueDate;
}

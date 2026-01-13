package com.symphony.task_service.dto.request;

import com.symphony.task_service.model.ProjectStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateProjectRequest {
    @NotBlank(message = "Project name must NOT be empty")
    @Size(max = 255, message = "Project name must not exceed 255 characters.")
    private String name;

    @Size(max = 5000, message = "Project description must not exceed 5000 characters.")
    private String description;
    @NotNull(message = "Team ID is required")
    private Long teamId;
}

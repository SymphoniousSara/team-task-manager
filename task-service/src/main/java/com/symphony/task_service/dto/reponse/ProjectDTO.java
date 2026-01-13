package com.symphony.task_service.dto.reponse;

import com.symphony.task_service.model.ProjectStatus;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectDTO {
    private Long id;
    private String name;
    private String description;

    private Long teamId;
    private UserDTO createdBy;
    private ProjectStatus status;

    private List<TaskDTO> tasks;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Computed stats
    private ProjectStatistics statistics;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProjectStatistics {
        private Integer totalTasks;
        private Integer todoTasks;
        private Integer inProgressTasks;
        private Integer reviewTasks;
        private Integer doneTasks;
        private Integer overdueTasks;
    }


}

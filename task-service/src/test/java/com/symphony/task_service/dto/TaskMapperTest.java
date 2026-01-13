package com.symphony.task_service.dto;

import com.symphony.task_service.dto.mapper.TaskMapper;
import com.symphony.task_service.dto.request.CreateTaskRequest;
import com.symphony.task_service.model.Priority;
import com.symphony.task_service.model.Task;
import com.symphony.task_service.model.TaskStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@SpringBootTest
public class TaskMapperTest {
    @Autowired
    private TaskMapper taskMapper;

    @Test
    void shouldMapCreateRequestToEntity(){
        CreateTaskRequest createTaskRequest = CreateTaskRequest.builder()
                .projectId(1L)
                .title("Test Task")
                .description("Test Description")
                .priority(Priority.MEDIUM)
                .build();

        Task task = taskMapper.toEntity(createTaskRequest, 1L);

        assertThat(task).isNotNull();
        assertThat(task.getTitle()).isEqualTo("Test Task");
        assertThat(task.getDescription()).isEqualTo("Test Description");
        assertThat(task.getCreatedBy()).isEqualTo(1L);
        assertThat(task.getStatus()).isEqualTo(TaskStatus.TODO);
        assertThat(task.getPriority()).isEqualTo(Priority.MEDIUM);
    }
}

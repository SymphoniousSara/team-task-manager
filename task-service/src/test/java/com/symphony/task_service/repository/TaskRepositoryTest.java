package com.symphony.task_service.repository;

import com.symphony.task_service.model.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class TaskRepositoryTest {
    @Autowired
    private TaskRepository taskRepository;
    @Autowired
    private ProjectRepository projectRepository;

    @Test
    void findByProjectId() {
        Project project = Project.builder()
                .name("Test Project")
                .teamId(1L)
                .createdBy(2L)
                .status(ProjectStatus.ACTIVE)
                .build();

        project = projectRepository.save(project);

        Task task1 = Task.builder()
                .project(project)
                .title("Task 1")
                .createdBy(2L)
                .status(TaskStatus.TODO)
                .priority(Priority.MEDIUM)
                .build();

        Task task2 = Task.builder()
                .project(project)
                .title("Task 2")
                .createdBy(2L)
                .status(TaskStatus.TODO)
                .priority(Priority.MEDIUM)
                .build();

        taskRepository.save(task1);
        taskRepository.save(task2);

        List<Task> tasks = taskRepository.findByProjectId(project.getId());

        assertThat(tasks).hasSize(2);
        assertThat(tasks).extracting(Task::getTitle).containsExactlyInAnyOrder("Task 1", "Task 2");
    }

}

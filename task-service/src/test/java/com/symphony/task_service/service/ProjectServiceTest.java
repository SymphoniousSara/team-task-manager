package com.symphony.task_service.service;

import com.symphony.task_service.client.UserServiceClient;
import com.symphony.task_service.dto.mapper.ProjectMapper;
import com.symphony.task_service.dto.reponse.ProjectDTO;
import com.symphony.task_service.dto.reponse.UserDTO;
import com.symphony.task_service.dto.request.CreateProjectRequest;
import com.symphony.task_service.model.Project;
import com.symphony.task_service.model.ProjectStatus;
import com.symphony.task_service.repository.ProjectRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ProjectServiceTest {
    @Mock
    private UserServiceClient userServiceClient;
    @Mock
    private ProjectRepository projectRepository;
    @Mock
    private ProjectMapper projectMapper;
    @InjectMocks
    private ProjectService projectService;

    @Test
    void shouldCreateProject(){
        CreateProjectRequest request = CreateProjectRequest.builder()
                .name("Test Project")
                .description("Test Description")
                .teamId(1L)
                .build();

        Project project = Project.builder()
                .id(1L)
                .name("Test Project")
                .teamId(1L)
                .createdBy(1L)
                .status(ProjectStatus.ACTIVE)
                .build();

        UserDTO creator = UserDTO.builder()
                .id(1L)
                .name("Sara")
                .email("sara@google.com")
                .build();

        ProjectDTO expectedDto = ProjectDTO.builder()
                .id(1L)
                .name("Test Project")
                .teamId(1L)
                .status(ProjectStatus.ACTIVE)
                .createdBy(creator)
                .build();


        when(userServiceClient.isTeamMember(anyLong(), anyLong())).thenReturn(true);
        when(projectMapper.toEntity(any(), anyLong())).thenReturn(project);
        when(projectRepository.save(any())).thenReturn(project);
        when(userServiceClient.getUser(anyLong())).thenReturn(creator);
        when(projectMapper.toDTO(any(Project.class), any(UserDTO.class))).thenReturn(expectedDto);

        ProjectDTO result = projectService.createProject(request, 1L);

        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("Test Project");
        assertThat(result.getStatus()).isEqualTo(ProjectStatus.ACTIVE);
    }
}

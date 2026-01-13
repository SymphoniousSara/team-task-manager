package com.symphony.task_service.service;

import com.symphony.task_service.client.UserServiceClient;
import com.symphony.task_service.dto.mapper.ProjectMapper;
import com.symphony.task_service.dto.request.CreateProjectRequest;
import com.symphony.task_service.dto.request.UpdateProjectRequest;
import com.symphony.task_service.dto.reponse.ProjectDTO;
import com.symphony.task_service.dto.reponse.UserDTO;
import com.symphony.task_service.exception.ProjectNotFoundException;
import com.symphony.task_service.exception.UnauthorizedException;
import com.symphony.task_service.model.Project;
import com.symphony.task_service.model.ProjectStatus;
import com.symphony.task_service.model.TaskStatus;
import com.symphony.task_service.repository.ProjectRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final ProjectMapper projectMapper;
    private final UserServiceClient userServiceClient;

    @Transactional
    public ProjectDTO createProject(CreateProjectRequest request, Long currentUserId) {
        log.info("Creating project '{}' for team {} by user {}",
                request.getName(), request.getTeamId(), currentUserId);

//        // Verify user is member of the team
        Boolean isMember = userServiceClient.isTeamMember(request.getTeamId(), currentUserId);
        if (!isMember) {
            throw new UnauthorizedException("You must be a member of the team to create projects");
        }

        Project project = projectMapper.toEntity(request, currentUserId);
        project.setStatus(ProjectStatus.ACTIVE);
        Project savedProject = projectRepository.save(project);

        // Fetch creator info and return DTO
        UserDTO creator = userServiceClient.getUser(currentUserId);
        return projectMapper.toDTO(savedProject, creator);
    }

    public ProjectDTO getProject(Long projectId) {
        log.info("Fetching project {}", projectId);

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ProjectNotFoundException(projectId));

        UserDTO creator = userServiceClient.getUser(project.getCreatedBy());
        return projectMapper.toDTO(project, creator);
    }

    public List<ProjectDTO> getProjectsByTeam(Long teamId) {
        log.info("Fetching projects for team {}", teamId);

        List<Project> projects = projectRepository.findByTeamId(teamId);
        return projectMapper.toDTOList(projects);
    }

    public List<ProjectDTO> getActiveProjects(Long teamId) {
        log.info("Fetching active projects for team {}", teamId);

        List<Project> projects = projectRepository.findActiveProjectsByTeamId(teamId);
        return projectMapper.toDTOList(projects);
    }

    @Transactional
    public ProjectDTO updateProject(Long projectId, UpdateProjectRequest request, Long currentUserId) {
        log.info("Updating project {} by user {}", projectId, currentUserId);

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ProjectNotFoundException(projectId));

        Long teamId = project.getTeamId();

        Boolean isMember = userServiceClient.isTeamMember(teamId, currentUserId);
        if (!isMember) {
            throw new UnauthorizedException("You must be a team member to update this project");
        }

        projectMapper.updateEntity(request, project);

        Project updated = projectRepository.save(project);
        UserDTO creator = userServiceClient.getUser(updated.getCreatedBy());

        return projectMapper.toDTO(updated, creator);
    }

    @Transactional
    public void deleteProject(Long projectId, Long currentUserId) {
        log.info("Deleting project {} by user {}", projectId, currentUserId);

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ProjectNotFoundException(projectId));

        if (!project.getCreatedBy().equals(currentUserId)) {
            throw new UnauthorizedException("Only the project creator can delete this project");
        }

        projectRepository.delete(project);
        log.info("Project {} deleted successfully", projectId);
    }

    public ProjectDTO getProjectWithStatistics(Long projectId) {
        log.info("Fetching project {} with statistics", projectId);

        Project project = projectRepository.findByIdWithTasks(projectId)
                .orElseThrow(() -> new ProjectNotFoundException(projectId));

        UserDTO creator = userServiceClient.getUser(project.getCreatedBy());
        ProjectDTO dto = projectMapper.toDTO(project, creator);

        // Compute and set statistics
        ProjectDTO.ProjectStatistics stats = computeStatistics(project);
        dto.setStatistics(stats);

        return dto;
    }

    private ProjectDTO.ProjectStatistics computeStatistics(Project project) {
        int totalTasks = project.getTasks().size();
        int todoTasks = (int) project.getTasks().stream()
                .filter(task -> task.getStatus() == TaskStatus.TODO)
                .count();
        int inProgressTasks = (int) project.getTasks().stream()
                .filter(task -> task.getStatus() == TaskStatus.IN_PROGRESS)
                .count();
        int reviewTasks = (int) project.getTasks().stream()
                .filter(task -> task.getStatus() == TaskStatus.REVIEW)
                .count();
        int doneTasks = (int) project.getTasks().stream()
                .filter(task -> task.getStatus() == TaskStatus.DONE)
                .count();
        int overdueTasks = (int) project.getTasks().stream()
                .filter(task -> task.getDueDate() != null
                        && task.getDueDate().isBefore(LocalDate.now())
                        && task.getStatus() != TaskStatus.DONE)
                .count();

        return ProjectDTO.ProjectStatistics.builder()
                .totalTasks(totalTasks)
                .todoTasks(todoTasks)
                .inProgressTasks(inProgressTasks)
                .reviewTasks(reviewTasks)
                .doneTasks(doneTasks)
                .overdueTasks(overdueTasks)
                .build();
    }

    public List<ProjectDTO> getAllProjectsForUser(Long userId) {
        log.info("Fetching all projects for user {}", userId);

        try {
            List<Long> teamIds = userServiceClient.getUserTeams(userId);

            if (teamIds == null || teamIds.isEmpty()) {
                log.warn("User {} has no teams", userId);
                return Collections.emptyList();
            }

            log.debug("User {} is member of teams: {}", userId, teamIds);

            List<Project> projects = projectRepository.findByTeamIdIn(teamIds);
            return projectMapper.toDTOList(projects);

        } catch (Exception e) {
            log.error("Failed to get projects for user {}: {}", userId, e.getMessage(), e);
            return Collections.emptyList();
        }
    }
}
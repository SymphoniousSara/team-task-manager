package com.symphony.task_service.controller;

import com.symphony.task_service.client.UserServiceClient;
import com.symphony.task_service.dto.mapper.ProjectMapper;
import com.symphony.task_service.dto.reponse.ProjectDTO;
import com.symphony.task_service.dto.request.CreateProjectRequest;
import com.symphony.task_service.dto.request.UpdateProjectRequest;
import com.symphony.task_service.model.Project;
import com.symphony.task_service.repository.ProjectRepository;
import com.symphony.task_service.service.ProjectService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
@Slf4j
public class ProjectController {
    private final ProjectService projectService;
    private final ProjectMapper projectMapper;
    private final ProjectRepository projectRepository;
    private final UserServiceClient userServiceClient;

    @PostMapping
    public ResponseEntity<ProjectDTO> createProject(@Valid @RequestBody CreateProjectRequest createProjectRequest, HttpServletRequest httpRequest) {
        Long currentUserId = (Long) httpRequest.getAttribute("X-User-Id");
        log.info("Received request to create project {}", createProjectRequest);

        ProjectDTO createdProject = projectService.createProject(createProjectRequest, currentUserId);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdProject);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProjectDTO> getProject(@PathVariable Long id) {
        log.info("REST request to get project: {}", id);
        ProjectDTO project = projectService.getProject(id);
        return ResponseEntity.ok(project);
    }

    // This has nothing in the () because teamId is extracted from the query parameter
    @GetMapping
    public ResponseEntity<List<ProjectDTO>> getProjects(@RequestParam(required = false) Long teamId, HttpServletRequest httpRequest) {

        Long currentUserId = (Long) httpRequest.getAttribute("X-User-Id");

        if (teamId != null) {
            // Get projects for specific team
            log.info("REST request to get team projects for team: {}", teamId);
            List<ProjectDTO> teamProjects = projectService.getProjectsByTeam(teamId);
            return ResponseEntity.ok(teamProjects);
        } else {
            // Get all projects for user's teams
            log.info("REST request to get all projects for user: {}", currentUserId);
            List<ProjectDTO> userProjects = projectService.getAllProjectsForUser(currentUserId);
            return ResponseEntity.ok(userProjects);
        }
    }

    public List<ProjectDTO> getAllProjectsForUser(Long userId) {
        log.info("Fetching all projects for user {}", userId);

        try {
            log.info("Calling User Service to get teams for user {}", userId);
            List<Long> teamIds = userServiceClient.getUserTeams(userId);
            log.info("Received team IDs: {}", teamIds);

            if (teamIds == null || teamIds.isEmpty()) {
                log.warn("User {} has no teams", userId);
                return Collections.emptyList();
            }

            log.info("Querying projects for teams: {}", teamIds);
            List<Project> projects = projectRepository.findByTeamIdIn(teamIds);
            log.info("Found {} projects", projects.size());

            List<ProjectDTO> projectDTOs = projectMapper.toDTOList(projects);
            log.info("Mapped to {} DTOs", projectDTOs != null ? projectDTOs.size() : 0);

            return projectDTOs;

        } catch (Exception e) {
            log.error("Failed to get projects for user {}: {}", userId, e.getMessage(), e);
            return Collections.emptyList();
        }
    }

    @GetMapping("/active")
    public ResponseEntity<List<ProjectDTO>> getActiveProjects(@RequestParam Long teamId) {
        log.info("REST request to get active projects for team : {}", teamId);
        List<ProjectDTO> activeProjects = projectService.getActiveProjects(teamId);
        return ResponseEntity.ok(activeProjects);
    }

    @GetMapping("/{id}/statistics")
    public ResponseEntity<ProjectDTO> getProjectStatistics(@PathVariable Long id) {
        log.info("REST request to get project statistics for project : {}", id);
        ProjectDTO projectStatistics = projectService.getProjectWithStatistics(id);
        return ResponseEntity.ok(projectStatistics);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProjectDTO> updateProject(@PathVariable Long id, @Valid @RequestBody UpdateProjectRequest updateProjectRequest, HttpServletRequest httpRequest) {

        Long currentUserId = (Long) httpRequest.getAttribute("X-User-Id");
        log.info("Received request to update project {}", updateProjectRequest);
        ProjectDTO updatedProject = projectService.updateProject(id, updateProjectRequest, currentUserId);
        return ResponseEntity.ok(updatedProject);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ProjectDTO> deleteProject(@PathVariable Long id, HttpServletRequest httpRequest) {
        Long currentUserId = (Long) httpRequest.getAttribute("X-User-Id");
        log.info("REST request to delete project : {}", id);
        projectService.deleteProject(id, currentUserId);
        return ResponseEntity.noContent().build();
    }

}

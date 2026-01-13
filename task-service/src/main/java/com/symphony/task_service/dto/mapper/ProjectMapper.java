package com.symphony.task_service.dto.mapper;

import com.symphony.task_service.dto.request.CreateProjectRequest;
import com.symphony.task_service.dto.request.UpdateProjectRequest;
import com.symphony.task_service.dto.reponse.ProjectDTO;
import com.symphony.task_service.dto.reponse.UserDTO;
import com.symphony.task_service.model.Project;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ProjectMapper {

    @Mapping(target = "statistics", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "tasks", ignore = true)
    ProjectDTO toDTO(Project project);

    default ProjectDTO toDTO(Project project, UserDTO creator) {
        ProjectDTO dto = toDTO(project);  // Call the MapStruct-generated method
        dto.setCreatedBy(creator);        // Add creator info
        return dto;
    }

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdBy", source = "createdByUserId")
    @Mapping(target = "name", source = "request.name")
    @Mapping(target = "description", source = "request.description")
    @Mapping(target = "teamId", source = "request.teamId")
    @Mapping(target = "status", constant = "ACTIVE")
    @Mapping(target = "tasks", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Project toEntity(CreateProjectRequest request, Long createdByUserId);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "teamId", ignore = true)
    @Mapping(target = "name", source = "name")
    @Mapping(target = "description", source = "description")
    @Mapping(target = "status", source = "status")
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "tasks", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntity(UpdateProjectRequest request, @MappingTarget Project project);

    List<ProjectDTO> toDTOList(List<Project> projects);
}
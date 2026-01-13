package com.symphony.task_service.dto.mapper;

import com.symphony.task_service.dto.request.CreateTaskRequest;
import com.symphony.task_service.dto.request.UpdateTaskRequest;
import com.symphony.task_service.dto.reponse.TaskDTO;
import com.symphony.task_service.dto.reponse.UserDTO;
import com.symphony.task_service.model.Task;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring")
public interface TaskMapper {

    @Mapping(target = "projectId", source = "project.id")
    @Mapping(target = "assignee", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "comments", ignore = true)
    @Mapping(target = "commentCount", expression = "java(task.getComments() != null ? task.getComments().size() : 0)")
    @Mapping(target = "isOverdue", ignore = true)
    TaskDTO toDTO(Task task);

    default TaskDTO toDTO(Task task, UserDTO assignee, UserDTO creator) {
        TaskDTO dto = toDTO(task);  // Call the MapStruct-generated method
        dto.setAssignee(assignee);  // Add assignee info (can be null)
        dto.setCreatedBy(creator);  // Add creator info
        return dto;
    }

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "project", ignore = true)
    @Mapping(target = "createdBy", source = "createdByUserId")
    @Mapping(target = "title", source = "request.title")
    @Mapping(target = "description", source = "request.description")
    @Mapping(target = "assigneeId", source = "request.assigneeId")
    @Mapping(target = "status", constant = "TODO")
    @Mapping(target = "priority", source = "request.priority", defaultValue = "MEDIUM")
    @Mapping(target = "dueDate", source = "request.dueDate")
    @Mapping(target = "comments", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Task toEntity(CreateTaskRequest request, Long createdByUserId);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "project", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "comments", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntity(UpdateTaskRequest request, @MappingTarget Task task);

    List<TaskDTO> toDTOList(List<Task> tasks);
}
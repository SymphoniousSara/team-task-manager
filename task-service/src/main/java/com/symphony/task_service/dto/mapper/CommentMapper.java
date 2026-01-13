package com.symphony.task_service.dto.mapper;

import com.symphony.task_service.dto.request.CreateCommentRequest;
import com.symphony.task_service.dto.reponse.CommentDTO;
import com.symphony.task_service.dto.reponse.UserDTO;
import com.symphony.task_service.model.Comment;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CommentMapper {

    @Mapping(target = "taskId", source = "task.id")
    @Mapping(target = "author", ignore = true)
    CommentDTO toDTO(Comment comment);

    default CommentDTO toDTO(Comment comment, UserDTO author) {
        CommentDTO dto = toDTO(comment);  // Call the MapStruct-generated method
        dto.setAuthor(author);            // Add author info
        return dto;
    }

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "task", ignore = true)
    @Mapping(target = "userId", source = "userId")
    @Mapping(target = "content", source = "request.content")
    @Mapping(target = "createdAt", ignore = true)
    Comment toEntity(CreateCommentRequest request, Long userId);

    List<CommentDTO> toDTOList(List<Comment> comments);
}
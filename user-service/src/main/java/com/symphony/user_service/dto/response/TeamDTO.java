package com.symphony.user_service.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TeamDTO {
    private Long id;
    private String name;
    private String description;
    private LocalDateTime createdAt;
}

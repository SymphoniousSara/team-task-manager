package com.symphony.user_service.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO {
    private Long id;
    private String email;
    private String name;
    private String googleId;
    private String profilePictureUrl;
    private Set<String> roles;  // Just role names, not full objects
    private LocalDateTime createdAt;
}
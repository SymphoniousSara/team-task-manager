package com.symphony.task_service.client;

import com.symphony.task_service.dto.reponse.UserDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

// Okay so apparently Feign client calls the User Service - making HTTP requests to fetch user data

@FeignClient(name = "user-service", url = "${user-service.url}")
public interface UserServiceClient {
    @GetMapping("/api/users/{id}")
    UserDTO getUser(@PathVariable("id") Long id);

    @GetMapping("/api/teams/{teamId}/members/{userId}/verify")
    Boolean isTeamMember(@PathVariable("teamId") Long teamId, @PathVariable("userId") Long userId);

    @GetMapping("/api/users/{userId}/teams")
    List<Long> getUserTeams(@PathVariable("userId") Long userId);

}

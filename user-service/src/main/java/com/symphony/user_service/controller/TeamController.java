package com.symphony.user_service.controller;

import com.symphony.user_service.dto.request.CreateTeamRequest;
import com.symphony.user_service.dto.response.TeamDTO;
import com.symphony.user_service.model.Team;
import com.symphony.user_service.repository.UserRepository;
import com.symphony.user_service.service.TeamService;
import com.symphony.user_service.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/teams")
@RequiredArgsConstructor
@Slf4j
public class TeamController {
    private final TeamService teamService;
    private final UserRepository userRepository;

//    @GetMapping("/")
//    public ResponseEntity<TeamDTO> createTeam(
//            @Valid @RequestBody CreateTeamRequest request,
//            HttpServletRequest httpRequest
//    ) {
//        Long currentUserId = (Long) httpRequest.getSession().getAttribute("X-User_Id");
//        TeamDTO teamDTO = teamService.createTeam(request, currentUserId);
//        return ResponseEntity.status(HttpStatus.CREATED).body(teamDTO);
//    }

    @GetMapping("{teamId}/members/{userId}/verify")
    public ResponseEntity<Boolean> verifyTeamMembership(
            @PathVariable Long teamId,
            @PathVariable Long userId
    ){
        log.info("Verify if user {} is member of team {}", userId, teamId);
        boolean isMember = teamService.isUserMemberOfTeam(teamId, userId);
        return ResponseEntity.ok(isMember);
    }
}

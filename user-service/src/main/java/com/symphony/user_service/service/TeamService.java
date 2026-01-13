package com.symphony.user_service.service;

import com.symphony.user_service.dto.request.CreateTeamRequest;
import com.symphony.user_service.dto.response.TeamDTO;
import com.symphony.user_service.model.Team;
import com.symphony.user_service.model.User;
import com.symphony.user_service.repository.TeamRepository;
import com.symphony.user_service.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.Builder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class TeamService {
    private final TeamRepository teamRepository;
    private final UserRepository userRepository;

    public boolean isUserMemberOfTeam(Long teamId, Long userId) {
        log.debug("Checking if user {} is member of team with id {}", userId,teamId);
        boolean isMember = teamRepository.existsByIdAndMembers_Id(teamId,userId);
        log.debug("User {} is {} member of team with id {}", userId, isMember? "" : "NOT", teamId);
        return isMember;
    }

//    public TeamDTO createTeam(@Valid CreateTeamRequest request, Long currentUserId) {
//        Team team = new Team();
//        team.setName(request.getName());
//        team.setDescription(request.getDescription());
//        team = teamRepository.save(team);
//
//        User user = userRepository.findById(currentUserId)
//                .orElseThrow(() -> new IllegalArgumentException("User not found with id " + currentUserId));
//
//        teamRepository.addMemberToTeam(team.getId(), user.getId());
//
//        return mapToDTO(team);
//
//    }
}

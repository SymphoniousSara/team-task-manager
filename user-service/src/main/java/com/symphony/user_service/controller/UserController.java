package com.symphony.user_service.controller;
import com.symphony.user_service.model.Role;
import com.symphony.user_service.model.Team;
import com.symphony.user_service.model.User;
import com.symphony.user_service.repository.TeamRepository;
import com.symphony.user_service.repository.UserRepository;
import com.symphony.user_service.service.TeamService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.stream.Collectors;
import com.symphony.user_service.dto.request.CreateUserRequest;
import com.symphony.user_service.dto.response.UserDTO;
import com.symphony.user_service.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserRepository userRepository;
    private final UserService userService;
    private final TeamRepository teamRepository;

    @GetMapping("/me")
    public ResponseEntity<UserDTO> getCurrentUser() {
        log.info("Getting current user profile");
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !(authentication.getPrincipal() instanceof Long)) {
            log.error("No valid authentication found");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        Long userId = (Long) authentication.getPrincipal();

        log.info("Fetching user with ID: {}", userId);
        UserDTO userDTO = userService.getCurrentUserById(userId);

        return ResponseEntity.ok(userDTO);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserDTO> getUserById(@PathVariable Long id) {
        log.info("Getting user with ID: {}", id);
        UserDTO user = userService.getUserById(id);
        return ResponseEntity.ok(user);
    }

    @GetMapping("/email/{email}")
    public ResponseEntity<UserDTO> getUserByEmail(@PathVariable String email) {
        log.info("Getting user with email: {}", email);
        UserDTO user = userService.getUserByEmail(email);
        return ResponseEntity.ok(user);
    }

    @PostMapping
    public ResponseEntity<UserDTO> createUser(@Valid @RequestBody CreateUserRequest request) {
        log.info("Creating new user with email: {}", request.getEmail());
        UserDTO user = userService.createUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(user);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        log.info("Admin deleting user with ID: {}", id);
        // We'll implement this later
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{userId}/teams")
    public ResponseEntity<List<Long>> getUserTeams(@PathVariable Long userId) {
        log.info("REST request to get teams for user: {}", userId);
        List<Long> teamIds = userRepository.findTeamIdsByUserId(userId);
        return ResponseEntity.ok(teamIds);
    }

}

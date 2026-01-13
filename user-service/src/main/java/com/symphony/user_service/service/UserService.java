package com.symphony.user_service.service;

import com.symphony.user_service.dto.request.CreateUserRequest;
import com.symphony.user_service.dto.response.UserDTO;
import com.symphony.user_service.exception.UserAlreadyExistsException;
import com.symphony.user_service.exception.UserNotFoundException;
import com.symphony.user_service.model.Role;
import com.symphony.user_service.model.User;
import com.symphony.user_service.repository.RoleRepository;
import com.symphony.user_service.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    @Transactional
    public UserDTO createUser(CreateUserRequest request) {
        log.info("Creating user with email: {}", request.getEmail());

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new UserAlreadyExistsException("User with email " + request.getEmail() + " already exists");
        }

        // Get default MEMBER role
        Role memberRole = roleRepository.findByName("ROLE_MEMBER")
                .orElseThrow(() -> new RuntimeException("Default role not found"));

        // Create a mutable set
        Set<Role> roles = new HashSet<>();
        roles.add(memberRole);

        User user = User.builder()
                .email(request.getEmail())
                .name(request.getName())
                .roles(roles)
                .build();

        User savedUser = userRepository.save(user);
        log.info("User created successfully with ID: {}", savedUser.getId());

        return mapToDTO(savedUser);
    }

    @Transactional(readOnly = true)
    public UserDTO getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found with ID: " + id));
        return mapToDTO(user);
    }

    @Transactional(readOnly = true)
    public UserDTO getUserByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found with email: " + email));
        return mapToDTO(user);
    }

    @Transactional
    public User findOrCreateOAuthUser(String email, String name, String googleId, String pictureUrl) {

        if(googleId == null) {
            throw new IllegalArgumentException("Google Id cannot be null");
        }

        return userRepository.findByGoogleId(googleId)
                .orElseGet(() -> {
                    log.info("Creating new OAuth user: {}", email);

                    Role memberRole = roleRepository.findByName("ROLE_MEMBER")
                            .orElseThrow(() -> new RuntimeException("Default role not found"));

                    // Create a mutable set
                    Set<Role> roles = new HashSet<>();
                    roles.add(memberRole);

                    User newUser = User.builder()
                            .email(email)
                            .name(name)
                            .googleId(googleId)
                            .profilePictureUrl(pictureUrl)
                            .roles(roles)
                            .build();

                    return userRepository.save(newUser);
                });
    }

    private UserDTO mapToDTO(User user) {
        return UserDTO.builder()
                .id(user.getId())
                .email(user.getEmail())
                .name(user.getName())
                .profilePictureUrl(user.getProfilePictureUrl())
                .roles(user.getRoles().stream()
                        .map(Role::getName)
                        .collect(Collectors.toSet()))
                .createdAt(user.getCreatedAt())
                .build();
    }

    public UserDTO getCurrentUserById(Long userId) {
        log.debug("Getting user by ID: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));

        return mapToDTO(user);
    }
}
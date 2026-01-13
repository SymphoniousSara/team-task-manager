package com.symphony.user_service.service;

import com.symphony.user_service.dto.request.CreateUserRequest;
import com.symphony.user_service.dto.response.UserDTO;
import com.symphony.user_service.exception.UserAlreadyExistsException;
import com.symphony.user_service.exception.UserNotFoundException;
import com.symphony.user_service.model.Role;
import com.symphony.user_service.model.User;
import com.symphony.user_service.repository.RoleRepository;
import com.symphony.user_service.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    @Mock
    private UserRepository userRepository;
    @Mock
    private RoleRepository roleRepository;
    @InjectMocks
    private UserService userService;

    private User testUser;
    private Role memberRole;
    private CreateUserRequest createUserRequest;

    // What we want established across all tests.
    @BeforeEach
    void setUp() {
        memberRole = Role.builder()
                .id(1L)
                .name("ROLE_MEMBER")
                .description("Regular team member")
                .build();

        Set<Role> roles = new HashSet<>();
        roles.add(memberRole);

        testUser = User.builder()
                .id(1L)
                .email("test@gmail.com")
                .name("Test User")
                .googleId("Google123")
                .profilePictureUrl("https://random.com")
                .roles(roles)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        createUserRequest = CreateUserRequest.builder()
                .email("test@gmail.com")
                .name("Test User")
                .build();
    }


    @Test
    // Returns DTO
    void createUser_withValidRequest() {
        when(userRepository.existsByEmail(createUserRequest.getEmail())).thenReturn(false);
        when(roleRepository.findByName("ROLE_MEMBER")).thenReturn(Optional.of(memberRole));
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        UserDTO result = userService.createUser(createUserRequest);

        assertThat(result).isNotNull();
        assertThat(result.getEmail()).isEqualTo("test@gmail.com");
        assertThat(result.getName()).isEqualTo("Test User");
        assertThat(result.getRoles()).contains("ROLE_MEMBER");

        verify(userRepository).existsByEmail("test@gmail.com");
        verify(roleRepository).findByName("ROLE_MEMBER");
        verify(userRepository).save(any(User.class));
    }

    @Test
    // Throws exception
    void createUser_withDuplicateEmail() {
        when(userRepository.existsByEmail(createUserRequest.getEmail())).thenReturn(true);

        assertThatThrownBy(() -> userService.createUser(createUserRequest))
                .isInstanceOf(UserAlreadyExistsException.class)
                .hasMessageContaining("test@gmail.com")
                .hasMessageContaining("already exists");

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    // Returns DTO
    void getUserById_withExistingUser() {
        // Defining the behaviour wanted by the mock userRepo
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        UserDTO result = userService.getUserById(1L);


        // Asserting the values of the wanted result
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getEmail()).isEqualTo("test@gmail.com");
        assertThat(result.getName()).isEqualTo("Test User");
        assertThat(result.getRoles()).contains("ROLE_MEMBER");
        assertThat(result.getProfilePictureUrl()).isEqualTo("https://random.com");

        // Verification that the method is actually called
        verify(userRepository).findById(1L);
    }

    @Test
    // Throws Exception
    void getUserById_withNonExistingUser() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getUserById(1L))
                .isInstanceOf(UserNotFoundException.class)
                .hasMessageContaining("User not found");
        verify(userRepository).findById(1L);
    }

}

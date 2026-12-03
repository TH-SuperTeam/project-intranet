
package com.superteam.intranet.service;

import com.superteam.intranet.dto.user.profile.MyProfileResponse;
import com.superteam.intranet.mapper.user.UserMapper;
import com.superteam.intranet.model.user.User;
import com.superteam.intranet.repository.user.UserRepository;
import com.superteam.intranet.service.user.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;
import com.superteam.intranet.model.user.AccessRole;
import com.superteam.intranet.model.user.UserStatus;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    void getMyProfileShouldReturnUserProfile() {
        // Arrange
        User user = new User();

        MyProfileResponse expectedResponse = new MyProfileResponse(
                1L,
                "Anna",
                "Andersson",
                "anna@skolan.se",
                null,
                null,
                "My bio",
                null,
                null,
                null,
                null, // school
                null, // programId
                null, // programName
                null, // classId
                null, // className
                null  // classActive
        );

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        when(userMapper.toMyProfileResponse(user))
                .thenReturn(expectedResponse);

        // Act
        MyProfileResponse response = userService.getMyProfile(1L);

        // Assert
        assertSame(expectedResponse, response);

        verify(userRepository).findById(1L);
        verify(userMapper).toMyProfileResponse(user);
    }

    @Test
    void getMyProfileShouldThrow404WhenUserDoesNotExist() {
        // Arrange
        when(userRepository.findById(999L))
                .thenReturn(Optional.empty());

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> userService.getMyProfile(999L)
        );

        // Assert
        assertEquals(404, exception.getStatusCode().value());
        assertEquals("User not found", exception.getReason());

        verify(userRepository).findById(999L);
        verifyNoInteractions(userMapper);
    }

    @ParameterizedTest
    @EnumSource(
            value = UserStatus.class,
            names = "ACTIVE",
            mode = EnumSource.Mode.EXCLUDE
    )
    void getUserProfileByIdShouldThrow404WhenUserIsInactiveAndRequesterIsNotAdmin(
            UserStatus status
    ) {
        // Arrange
        User inactiveUser = new User();
        inactiveUser.setStatus(status);

        User currentUser = new User();
        currentUser.setAccessRole(AccessRole.USER);
        currentUser.setStatus(UserStatus.ACTIVE);

        when(userRepository.findById(2L))
                .thenReturn(Optional.of(inactiveUser));

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(currentUser));

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> userService.getUserProfileById(2L, 1L)
        );

        // Assert
        assertEquals(404, exception.getStatusCode().value());
        verifyNoInteractions(userMapper);
    }

    @ParameterizedTest
    @EnumSource(UserStatus.class)
    void getUserProfileByIdShouldAllowAdminRegardlessOfUserStatus(
            UserStatus status
    ) {
        // Arrange
        User targetUser = new User();
        targetUser.setStatus(status);

        User currentUser = new User();
        currentUser.setAccessRole(AccessRole.ADMIN);
        currentUser.setStatus(UserStatus.ACTIVE);

        when(userRepository.findById(2L))
                .thenReturn(Optional.of(targetUser));

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(currentUser));

        // Act
        assertDoesNotThrow(
                () -> userService.getUserProfileById(2L, 1L)
        );

        // Assert
        verify(userMapper).toProfileResponse(targetUser, true);
    }

    @Test
    void getUserProfileByIdShouldAllowRegularUserToViewActiveProfile() {
        // Arrange
        User targetUser = new User();
        targetUser.setStatus(UserStatus.ACTIVE);

        User currentUser = new User();
        currentUser.setAccessRole(AccessRole.USER);
        currentUser.setStatus(UserStatus.ACTIVE);

        when(userRepository.findById(2L))
                .thenReturn(Optional.of(targetUser));

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(currentUser));

        // Act
        assertDoesNotThrow(
                () -> userService.getUserProfileById(2L, 1L)
        );

        // Assert
        verify(userMapper).toProfileResponse(targetUser, false);
    }
}


package com.superteam.intranet.service;

import com.superteam.intranet.dto.user.profile.MyProfileResponse;
import com.superteam.intranet.mapper.user.UserMapper;
import com.superteam.intranet.model.school.SchoolName;
import com.superteam.intranet.model.user.AccessRole;
import com.superteam.intranet.model.user.User;
import com.superteam.intranet.model.user.UserStatus;
import com.superteam.intranet.model.user.UserType;
import com.superteam.intranet.repository.user.UserRepository;
import com.superteam.intranet.service.user.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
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
                null,  // className
                true   // classActive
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
}

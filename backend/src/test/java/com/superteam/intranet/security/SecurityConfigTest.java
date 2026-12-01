package com.superteam.intranet.security;

import com.superteam.intranet.config.SecurityConfig;
import com.superteam.intranet.controller.user.UserController;
import com.superteam.intranet.repository.user.UserRepository;
import com.superteam.intranet.service.user.UserService;
import com.superteam.intranet.model.user.User;
import com.superteam.intranet.model.user.UserType;
import com.superteam.intranet.model.user.UserStatus;
import com.superteam.intranet.model.user.AccessRole;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;

@WebMvcTest(UserController.class)
@Import(SecurityConfig.class)
class SecurityConfigTest {

    private void authenticateUser(UserType userType, AccessRole accessRole) {
        User user = mock(User.class);

        when(user.getId()).thenReturn(1L);
        when(user.getUserType()).thenReturn(userType);
        when(user.getAccessRole()).thenReturn(accessRole);
        when(user.isActive()).thenReturn(true);

        when(jwtService.isTokenValid("test-token"))
                .thenReturn(true);

        when(jwtService.extractUserId("test-token"))
                .thenReturn("1");

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));
    }

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UserRepository userRepository;

    @Test
    void unauthenticatedUserShouldNotAccessUsers() throws Exception {
        mockMvc.perform(get("/api/users"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(userService);
    }

    @Test
    void studentShouldNotCreateUser() throws Exception {
        authenticateUser(UserType.STUDENT, AccessRole.USER);

        mockMvc.perform(post("/api/users")
                        .header("Authorization", "Bearer test-token"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(userService);
    }

    @Test
    void teacherShouldNotCreateUser() throws Exception {
        authenticateUser(UserType.TEACHER, AccessRole.USER);

        mockMvc.perform(post("/api/users")
                        .header("Authorization", "Bearer test-token"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(userService);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "/api/users/2",
            "/api/users/2/status",
            "/api/users/2/role"
    })
    void studentShouldNotManageOtherUsers(String endpoint) throws Exception {
        authenticateUser(UserType.STUDENT, AccessRole.USER);

        mockMvc.perform(patch(endpoint)
                        .header("Authorization", "Bearer test-token"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(userService);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "/api/users/2",
            "/api/users/2/status",
            "/api/users/2/role"
    })
    void teacherShouldNotManageOtherUsers(String endpoint) throws Exception {
        authenticateUser(UserType.TEACHER, AccessRole.USER);

        mockMvc.perform(patch(endpoint)
                        .header("Authorization", "Bearer test-token"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(userService);
    }

    @Test
    void adminShouldBeAllowedToCreateUser() throws Exception {
        authenticateUser(UserType.TEACHER, AccessRole.ADMIN);

        mockMvc.perform(post("/api/users")
                        .header("Authorization", "Bearer test-token"))
                .andExpect(status().isBadRequest());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "/api/users/2",
            "/api/users/2/status",
            "/api/users/2/role"
    })
    void adminShouldBeAllowedToManageOtherUsers(String endpoint) throws Exception {
        authenticateUser(UserType.TEACHER, AccessRole.ADMIN);

        mockMvc.perform(patch(endpoint)
                        .header("Authorization", "Bearer test-token"))
                .andExpect(status().isBadRequest());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "/api/users",
            "/api/users/me",
            "/api/users/2"
    })
    void studentShouldBeAllowedToReadUsers(String endpoint) throws Exception {
        authenticateUser(UserType.STUDENT, AccessRole.USER);

        mockMvc.perform(get(endpoint)
                        .header("Authorization", "Bearer test-token"))
                .andDo(print())
                .andExpect(status().isOk());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "/api/users",
            "/api/users/me",
            "/api/users/2"
    })
    void teacherShouldBeAllowedToReadUsers(String endpoint) throws Exception {
        authenticateUser(UserType.TEACHER, AccessRole.USER);

        mockMvc.perform(get(endpoint)
                        .header("Authorization", "Bearer test-token"))
                .andExpect(status().isOk());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "/api/users/me",
            "/api/users/me/password"
    })
    void studentShouldBeAllowedToManageOwnProfile(String endpoint) throws Exception {
        authenticateUser(UserType.STUDENT, AccessRole.USER);

        mockMvc.perform(patch(endpoint)
                        .header("Authorization", "Bearer test-token"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void invalidTokenShouldNotGrantAccess() throws Exception {
        when(jwtService.isTokenValid("invalid-token"))
                .thenReturn(false);

        mockMvc.perform(get("/api/users")
                        .header("Authorization", "Bearer invalid-token"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(userService);
    }

    @Test
    void tokenForDeletedUserShouldNotGrantAccess() throws Exception {
        when(jwtService.isTokenValid("test-token"))
                .thenReturn(true);

        when(jwtService.extractUserId("test-token"))
                .thenReturn("1");

        when(userRepository.findById(1L))
                .thenReturn(Optional.empty());

        mockMvc.perform(get("/api/users")
                        .header("Authorization", "Bearer test-token"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(userService);
    }

    @Test
    void inactiveUserShouldNotAccessProtectedEndpoints() throws Exception {
        User user = mock(User.class);

        when(user.isActive()).thenReturn(false);

        when(jwtService.isTokenValid("test-token"))
                .thenReturn(true);

        when(jwtService.extractUserId("test-token"))
                .thenReturn("1");

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        mockMvc.perform(get("/api/users")
                        .header("Authorization", "Bearer test-token"))
                .andExpect(status().isUnauthorized());

        verify(user).isActive();
        verifyNoInteractions(userService);
    }
}
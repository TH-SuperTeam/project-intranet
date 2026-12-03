package com.superteam.intranet.security;

import com.superteam.intranet.config.SecurityConfig;
import com.superteam.intranet.controller.user.UserController;
import com.superteam.intranet.repository.user.UserRepository;
import com.superteam.intranet.service.user.UserService;
import com.superteam.intranet.model.user.User;
import com.superteam.intranet.model.user.UserType;
import com.superteam.intranet.model.user.AccessRole;
import com.superteam.intranet.dto.user.shared.UserResponse;
import com.superteam.intranet.controller.user.AuthController;
import com.superteam.intranet.service.user.AuthService;
import com.superteam.intranet.service.user.PasswordResetService;
import com.superteam.intranet.controller.news.NewsController;
import com.superteam.intranet.controller.news.PublicNewsController;
import com.superteam.intranet.service.news.NewsService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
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

@WebMvcTest({
        UserController.class,
        NewsController.class,
        PublicNewsController.class,
        AuthController.class
})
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

    @MockitoBean
    private NewsService newsService;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private PasswordResetService passwordResetService;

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

    @ParameterizedTest
    @EnumSource(UserType.class)
    void regularUserShouldNotManageNews(UserType userType) throws Exception {
        authenticateUser(userType, AccessRole.USER);

        mockMvc.perform(post("/api/news")
                        .header("Authorization", "Bearer test-token"))
                .andExpect(status().isForbidden());

        mockMvc.perform(put("/api/news/2")
                        .header("Authorization", "Bearer test-token"))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/api/news/2")
                        .header("Authorization", "Bearer test-token"))
                .andExpect(status().isForbidden());

        mockMvc.perform(patch("/api/news/2")
                        .header("Authorization", "Bearer test-token"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(newsService);
    }

    @Test
    void adminShouldBeAllowedToManageNews() throws Exception {
        authenticateUser(UserType.TEACHER, AccessRole.ADMIN);

        mockMvc.perform(post("/api/news")
                        .header("Authorization", "Bearer test-token"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(put("/api/news/2")
                        .header("Authorization", "Bearer test-token"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(delete("/api/news/2")
                        .header("Authorization", "Bearer test-token"))
                .andExpect(status().isNoContent());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "/api/news",
            "/api/news/2"
    })
    void unauthenticatedUserShouldNotAccessInternalNews(
            String endpoint
    ) throws Exception {
        mockMvc.perform(get(endpoint))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(newsService);
    }

    @Test
    void unauthenticatedUserShouldAccessPublicNews() throws Exception {
        mockMvc.perform(get("/api/public/news"))
                .andExpect(status().isOk());

        verify(newsService).getPublicNews();
    }

    @ParameterizedTest
    @EnumSource(UserType.class)
    void authenticatedUserShouldAccessInternalNews(
            UserType userType
    ) throws Exception {
        authenticateUser(userType, AccessRole.USER);

        UserResponse userResponse = mock(UserResponse.class);

        when(userResponse.userType()).thenReturn(userType);
        when(userResponse.accessRole()).thenReturn(AccessRole.USER);

        when(userService.getUserById(1L))
                .thenReturn(userResponse);

        mockMvc.perform(get("/api/news")
                        .header("Authorization", "Bearer test-token"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/news/2")
                        .header("Authorization", "Bearer test-token"))
                .andExpect(status().isOk());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "/api/auth/login",
            "/api/auth/forgot-password",
            "/api/auth/reset-password",
            "/api/auth/validate-reset-token"
    })
    void unauthenticatedUserShouldAccessPublicAuthEndpoints(
            String endpoint
    ) throws Exception {
        mockMvc.perform(post(endpoint))
                .andExpect(status().isBadRequest());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "/api/auth/logout",
            "/api/auth/future-endpoint"
    })
    void unauthenticatedUserShouldNotAccessProtectedAuthEndpoints(
            String endpoint
    ) throws Exception {
        mockMvc.perform(post(endpoint))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void authenticatedUserShouldBeAllowedToLogout() throws Exception {
        authenticateUser(UserType.STUDENT, AccessRole.USER);

        mockMvc.perform(post("/api/auth/logout")
                        .header("Authorization", "Bearer test-token"))
                .andExpect(status().isNoContent());
    }
}
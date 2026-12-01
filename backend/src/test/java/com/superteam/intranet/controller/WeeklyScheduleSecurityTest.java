
package com.superteam.intranet.controller;

import com.superteam.intranet.config.SecurityConfig;
import com.superteam.intranet.controller.schedule.WeeklyScheduleController;
import com.superteam.intranet.repository.user.UserRepository;
import com.superteam.intranet.security.JwtService;
import com.superteam.intranet.service.schedule.WeeklyScheduleService;
import com.superteam.intranet.service.user.UserService;
import com.superteam.intranet.model.user.AccessRole;
import com.superteam.intranet.model.user.User;
import com.superteam.intranet.model.user.UserType;

import java.util.Optional;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.http.HttpHeaders.AUTHORIZATION;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;


import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(WeeklyScheduleController.class)
@AutoConfigureMockMvc
@Import(SecurityConfig.class)
class WeeklyScheduleSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private WeeklyScheduleService weeklyScheduleService;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UserRepository userRepository;

    // ==================== Behörighet ====================

    // Oinloggad användare ska inte kunna skapa ett grundschema.
    @Test
    void createScheduleShouldReturnUnauthorizedWhenUserIsNotAuthenticated()
            throws Exception {

        mockMvc.perform(post("/api/weekly-schedules")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized());
    }


    // Oinloggad användare ska inte kunna skapa en schemaavvikelse.
    @Test
    void createOverrideShouldReturnUnauthorizedWhenUserIsNotAuthenticated()
            throws Exception {

        mockMvc.perform(post("/api/schedule-overrides")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized());
    }


    // Inloggad elev ska inte kunna skapa ett grundschema.
    @Test
    void createScheduleShouldReturnForbiddenWhenUserIsNotAuthorized()
            throws Exception {

        User student = mock(User.class);

        when(jwtService.isTokenValid("test-token")).thenReturn(true);
        when(jwtService.extractUserId("test-token")).thenReturn("1");
        when(userRepository.findById(1L)).thenReturn(Optional.of(student));

        when(student.getId()).thenReturn(1L);
        when(student.isActive()).thenReturn(true);
        when(student.getAccessRole()).thenReturn(AccessRole.USER);
        when(student.getUserType()).thenReturn(UserType.STUDENT);

        mockMvc.perform(post("/api/weekly-schedules")
                        .header(AUTHORIZATION, "Bearer test-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());
    }


    // Inloggad elev ska inte kunna skapa en schemaavvikelse.
    @Test
    void createOverrideShouldReturnForbiddenWhenUserIsNotAuthorized()
            throws Exception {

        User student = mock(User.class);

        when(jwtService.isTokenValid("test-token")).thenReturn(true);
        when(jwtService.extractUserId("test-token")).thenReturn("1");
        when(userRepository.findById(1L)).thenReturn(Optional.of(student));

        when(student.getId()).thenReturn(1L);
        when(student.isActive()).thenReturn(true);
        when(student.getAccessRole()).thenReturn(AccessRole.USER);
        when(student.getUserType()).thenReturn(UserType.STUDENT);

        mockMvc.perform(post("/api/schedule-overrides")
                        .header(AUTHORIZATION, "Bearer test-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());
    }
}

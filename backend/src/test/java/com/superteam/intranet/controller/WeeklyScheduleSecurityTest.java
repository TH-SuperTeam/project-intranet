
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
import com.superteam.intranet.dto.user.shared.UserResponse;
import com.superteam.intranet.controller.schedule.ScheduleOverrideController;
import com.superteam.intranet.service.schedule.ScheduleOverrideService;

import java.util.Optional;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.provider.EnumSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.http.HttpHeaders.AUTHORIZATION;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;


import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({
        WeeklyScheduleController.class,
        ScheduleOverrideController.class
})
@AutoConfigureMockMvc
@Import(SecurityConfig.class)
class WeeklyScheduleSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private WeeklyScheduleService weeklyScheduleService;

    @MockitoBean
    private ScheduleOverrideService scheduleOverrideService;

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


    // Inloggad lärare ska kunna skapa ett grundschema.
    @ParameterizedTest
    @EnumSource(AccessRole.class)
    void createScheduleShouldAllowAuthorizedUser(AccessRole accessRole)
            throws Exception {

        User teacher = mock(User.class);

        when(jwtService.isTokenValid("test-token")).thenReturn(true);
        when(jwtService.extractUserId("test-token")).thenReturn("2");
        when(userRepository.findById(2L)).thenReturn(Optional.of(teacher));

        when(teacher.getId()).thenReturn(2L);
        when(teacher.isActive()).thenReturn(true);
        when(teacher.getAccessRole()).thenReturn(accessRole);
        when(teacher.getUserType()).thenReturn(UserType.TEACHER);

        UserResponse teacherResponse = new UserResponse(
                2L,
                "Test",
                "Teacher",
                "teacher@test.se",
                UserType.TEACHER,
                AccessRole.USER,
                null, null, null, null, null, null, null, null
        );

        when(userService.getUserById(2L)).thenReturn(teacherResponse);

        mockMvc.perform(post("/api/weekly-schedules")
                        .header(AUTHORIZATION, "Bearer test-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "classId": 1,
                              "classroomId": 1,
                              "weekday": 1,
                              "startTime": "09:00:00",
                              "endTime": "10:00:00",
                              "validFrom": "2026-08-24",
                              "validUntil": "2027-06-01"
                            }
                            """))
                .andExpect(status().isCreated());
    }


    // Inloggad lärare ska kunna skapa en schemaavvikelse.
    @ParameterizedTest
    @EnumSource(AccessRole.class)
    void createOverrideShouldAllowAuthorizedUser(AccessRole accessRole) throws Exception {

        User teacher = mock(User.class);

        when(jwtService.isTokenValid("test-token")).thenReturn(true);
        when(jwtService.extractUserId("test-token")).thenReturn("2");
        when(userRepository.findById(2L)).thenReturn(Optional.of(teacher));

        when(teacher.getId()).thenReturn(2L);
        when(teacher.isActive()).thenReturn(true);
        when(teacher.getAccessRole()).thenReturn(accessRole);
        when(teacher.getUserType()).thenReturn(UserType.TEACHER);

        mockMvc.perform(post("/api/schedule-overrides")
                        .header(AUTHORIZATION, "Bearer test-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "weeklyScheduleId": 1,
                              "overrideType": "CANCEL",
                              "validFrom": "2026-08-24",
                              "validUntil": "2026-08-24",
                              "note": "Test av schemaavvikelse"
                            }
                            """))
                .andExpect(status().isCreated());
    }


    // Inloggad lärare ska kunna uppdatera ett grundschema.
    @ParameterizedTest
    @EnumSource(AccessRole.class)
    void updateScheduleShouldAllowAuthorizedUser(AccessRole accessRole) throws Exception {

        User teacher = mock(User.class);

        when(jwtService.isTokenValid("test-token")).thenReturn(true);
        when(jwtService.extractUserId("test-token")).thenReturn("2");
        when(userRepository.findById(2L)).thenReturn(Optional.of(teacher));

        when(teacher.getId()).thenReturn(2L);
        when(teacher.isActive()).thenReturn(true);
        when(teacher.getAccessRole()).thenReturn(accessRole);
        when(teacher.getUserType()).thenReturn(UserType.TEACHER);

        UserResponse teacherResponse = new UserResponse(
                2L,
                "Test",
                "Teacher",
                "teacher@test.se",
                UserType.TEACHER,
                AccessRole.USER,
                null, null, null, null, null, null, null, null
        );

        when(userService.getUserById(2L)).thenReturn(teacherResponse);

        mockMvc.perform(put("/api/weekly-schedules/1")
                        .header(AUTHORIZATION, "Bearer test-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "classId": 1,
                              "classroomId": 1,
                              "weekday": 1,
                              "startTime": "09:00:00",
                              "endTime": "10:00:00",
                              "validFrom": "2026-08-24",
                              "validUntil": "2027-06-01"
                            }
                            """))
                .andExpect(status().isOk());
    }


    // Inloggad lärare ska kunna ta bort ett grundschema.
    @ParameterizedTest
    @EnumSource(AccessRole.class)
    void deleteScheduleShouldAllowAuthorizedUser(AccessRole accessRole) throws Exception {

        User teacher = mock(User.class);

        when(jwtService.isTokenValid("test-token")).thenReturn(true);
        when(jwtService.extractUserId("test-token")).thenReturn("2");
        when(userRepository.findById(2L)).thenReturn(Optional.of(teacher));

        when(teacher.getId()).thenReturn(2L);
        when(teacher.isActive()).thenReturn(true);
        when(teacher.getAccessRole()).thenReturn(accessRole);
        when(teacher.getUserType()).thenReturn(UserType.TEACHER);

        UserResponse teacherResponse = new UserResponse(
                2L,
                "Test",
                "Teacher",
                "teacher@test.se",
                UserType.TEACHER,
                AccessRole.USER,
                null, null, null, null, null, null, null, null
        );

        when(userService.getUserById(2L)).thenReturn(teacherResponse);

        mockMvc.perform(delete("/api/weekly-schedules/1")
                        .header(AUTHORIZATION, "Bearer test-token"))
                .andExpect(status().isNoContent());
    }


    // Inloggad lärare ska kunna uppdatera en schemaavvikelse.
    @ParameterizedTest
    @EnumSource(AccessRole.class)
    void updateOverrideShouldAllowAuthorizedUser(AccessRole accessRole) throws Exception {

        User teacher = mock(User.class);

        when(jwtService.isTokenValid("test-token")).thenReturn(true);
        when(jwtService.extractUserId("test-token")).thenReturn("2");
        when(userRepository.findById(2L)).thenReturn(Optional.of(teacher));

        when(teacher.getId()).thenReturn(2L);
        when(teacher.isActive()).thenReturn(true);
        when(teacher.getAccessRole()).thenReturn(accessRole);
        when(teacher.getUserType()).thenReturn(UserType.TEACHER);

        mockMvc.perform(put("/api/schedule-overrides/1")
                        .header(AUTHORIZATION, "Bearer test-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "weeklyScheduleId": 1,
                              "overrideType": "CANCEL",
                              "validFrom": "2026-08-24",
                              "validUntil": "2026-08-24",
                              "note": "Uppdaterad schemaavvikelse"
                            }
                            """))
                .andExpect(status().isOk());
    }


    // Inloggad lärare ska kunna ta bort en schemaavvikelse.
    @ParameterizedTest
    @EnumSource(AccessRole.class)
    void deleteOverrideShouldAllowAuthorizedUser(AccessRole accessRole) throws Exception {

        User teacher = mock(User.class);

        when(jwtService.isTokenValid("test-token")).thenReturn(true);
        when(jwtService.extractUserId("test-token")).thenReturn("2");
        when(userRepository.findById(2L)).thenReturn(Optional.of(teacher));

        when(teacher.getId()).thenReturn(2L);
        when(teacher.isActive()).thenReturn(true);
        when(teacher.getAccessRole()).thenReturn(accessRole);
        when(teacher.getUserType()).thenReturn(UserType.TEACHER);

        mockMvc.perform(delete("/api/schedule-overrides/1")
                        .header(AUTHORIZATION, "Bearer test-token"))
                .andExpect(status().isNoContent());
    }

    // Inloggad student ska inte kunna uppdatera scheman eller avvikelser.
    @ParameterizedTest
    @ValueSource(strings = {
            "/api/weekly-schedules/1",
            "/api/schedule-overrides/1"
    })
    void updateShouldReturnForbiddenWhenUserIsStudent(String endpoint)
            throws Exception {

        User student = mock(User.class);

        when(jwtService.isTokenValid("test-token")).thenReturn(true);
        when(jwtService.extractUserId("test-token")).thenReturn("1");
        when(userRepository.findById(1L)).thenReturn(Optional.of(student));

        when(student.getId()).thenReturn(1L);
        when(student.isActive()).thenReturn(true);
        when(student.getAccessRole()).thenReturn(AccessRole.USER);
        when(student.getUserType()).thenReturn(UserType.STUDENT);

        mockMvc.perform(put(endpoint)
                        .header(AUTHORIZATION, "Bearer test-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());
    }

    // Inloggad student ska inte kunna ta bort scheman eller avvikelser.
    @ParameterizedTest
    @ValueSource(strings = {
            "/api/weekly-schedules/1",
            "/api/schedule-overrides/1"
    })
    void deleteShouldReturnForbiddenWhenUserIsStudent(String endpoint)
            throws Exception {

        User student = mock(User.class);

        when(jwtService.isTokenValid("test-token")).thenReturn(true);
        when(jwtService.extractUserId("test-token")).thenReturn("1");
        when(userRepository.findById(1L)).thenReturn(Optional.of(student));

        when(student.getId()).thenReturn(1L);
        when(student.isActive()).thenReturn(true);
        when(student.getAccessRole()).thenReturn(AccessRole.USER);
        when(student.getUserType()).thenReturn(UserType.STUDENT);

        mockMvc.perform(delete(endpoint)
                        .header(AUTHORIZATION, "Bearer test-token"))
                .andExpect(status().isForbidden());
    }
}

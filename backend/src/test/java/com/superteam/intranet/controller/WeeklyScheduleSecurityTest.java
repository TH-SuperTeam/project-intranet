
package com.superteam.intranet.controller;

import com.superteam.intranet.config.SecurityConfig;
import com.superteam.intranet.controller.schedule.WeeklyScheduleController;
import com.superteam.intranet.repository.user.UserRepository;
import com.superteam.intranet.security.JwtService;
import com.superteam.intranet.service.schedule.WeeklyScheduleService;
import com.superteam.intranet.service.user.UserService;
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
}

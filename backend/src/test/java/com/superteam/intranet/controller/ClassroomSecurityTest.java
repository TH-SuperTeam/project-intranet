package com.superteam.intranet.controller;

import com.superteam.intranet.config.SecurityConfig;
import com.superteam.intranet.controller.classroom.ClassroomController;
import com.superteam.intranet.service.classroom.ClassroomTodayService;
import com.superteam.intranet.service.classroom.ClassroomService;
import com.superteam.intranet.security.JwtService;
import com.superteam.intranet.repository.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ClassroomController.class)
@AutoConfigureMockMvc
@Import(SecurityConfig.class)
class ClassroomSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ClassroomService classroomService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private ClassroomTodayService classroomTodayService;

    // ==================== Publik åtkomst ====================

    // Oinloggad användare ska kunna hämta dagens klassrumsfördelning.
    @Test
    void getTodayShouldAllowAccessWithoutAuthentication() throws Exception {

        mockMvc.perform(get("/api/classrooms/today"))
                .andExpect(status().isOk());
    }
}
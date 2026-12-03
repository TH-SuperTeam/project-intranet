package com.superteam.intranet.controller;

import com.superteam.intranet.controller.schedule.WeeklyScheduleController;
import com.superteam.intranet.service.schedule.WeeklyScheduleService;
import com.superteam.intranet.service.user.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(WeeklyScheduleController.class)
@AutoConfigureMockMvc(addFilters = false)
class WeeklyScheduleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private WeeklyScheduleService weeklyScheduleService;

    @MockitoBean
    private UserService userService;


    // ==================== Skapa grundschema ====================

    // Testar att veckodag utanför intervallet 1–7 ger BAD_REQUEST.
    @Test
    void createScheduleShouldReturnBadRequestWhenWeekdayIsOutsideRange()
            throws Exception {

        mockMvc.perform(post("/api/weekly-schedules")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "classId": 1,
                                  "classroomId": 1,
                                  "weekday": 8,
                                  "startTime": "09:00:00",
                                  "endTime": "10:00:00",
                                  "validFrom": "2026-08-24",
                                  "validUntil": "2027-06-01"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(weeklyScheduleService);
    }

    // Testar att saknad veckodag ger BAD_REQUEST.
    @Test
    void createScheduleShouldReturnBadRequestWhenWeekdayIsMissing()
            throws Exception {

        mockMvc.perform(post("/api/weekly-schedules")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "classId": 1,
                              "classroomId": 1,
                              "startTime": "09:00:00",
                              "endTime": "10:00:00",
                              "validFrom": "2026-08-24",
                              "validUntil": "2027-06-01"
                            }
                            """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(weeklyScheduleService);
    }
}
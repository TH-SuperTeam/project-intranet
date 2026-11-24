
package com.superteam.intranet.service;

import com.superteam.intranet.dto.WeeklyScheduleResponse;
import com.superteam.intranet.mapper.WeeklyScheduleMapper;
import com.superteam.intranet.model.WeeklySchedule;
import com.superteam.intranet.repository.ClassroomRepository;
import com.superteam.intranet.repository.ScheduleOverrideRepository;
import com.superteam.intranet.repository.SchoolClassRepository;
import com.superteam.intranet.repository.WeeklyScheduleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WeeklyScheduleServiceTest {

    @Mock
    private WeeklyScheduleRepository weeklyScheduleRepository;

    @Mock
    private SchoolClassRepository schoolClassRepository;

    @Mock
    private ClassroomRepository classroomRepository;

    @Mock
    private WeeklyScheduleMapper weeklyScheduleMapper;

    @Mock
    private ScheduleOverrideRepository scheduleOverrideRepository;

    @InjectMocks
    private WeeklyScheduleService weeklyScheduleService;


    // ==================== Filtrering efter klass ====================

    @Test
    void getSchedulesShouldFilterByClassId() {

        // Arrange
        // Förbered ett schema som ska returneras när vi filtrerar på klassens ID.
        WeeklySchedule schedule = new WeeklySchedule();

        WeeklyScheduleResponse expectedResponse =
                new WeeklyScheduleResponse(
                        1L,
                        1L,
                        "HT25",
                        1L,
                        "Fullstacksalen",
                        1,
                        LocalTime.of(9, 0),
                        LocalTime.of(10, 0),
                        LocalDate.of(2026, 8, 24),
                        LocalDate.of(2027, 6, 1)
                );

        when(schoolClassRepository.existsById(1L))
                .thenReturn(true);

        when(weeklyScheduleRepository.findBySchoolClass_Id(1L))
                .thenReturn(List.of(schedule));

        when(weeklyScheduleMapper.toResponse(schedule))
                .thenReturn(expectedResponse);

        // Act
        List<WeeklyScheduleResponse> result =
                weeklyScheduleService.getSchedules(1L, null);

        // Assert
        assertEquals(List.of(expectedResponse), result);

        // Kontrollera att filtreringen görs i repositoryt
        // och att alla scheman inte hämtas.
        verify(weeklyScheduleRepository)
                .findBySchoolClass_Id(1L);

        verify(weeklyScheduleRepository, never())
                .findAll();
    }


    // ==================== Filtrering efter klassrum ====================

    @Test
    void getSchedulesShouldFilterByClassroomId() {

        // Arrange
        WeeklySchedule schedule = new WeeklySchedule();

        WeeklyScheduleResponse expectedResponse =
                new WeeklyScheduleResponse(
                        1L,
                        1L,
                        "HT25",
                        1L,
                        "Fullstacksalen",
                        1,
                        LocalTime.of(9, 0),
                        LocalTime.of(10, 0),
                        LocalDate.of(2026, 8, 24),
                        LocalDate.of(2027, 6, 1)
                );

        when(classroomRepository.existsById(1L))
                .thenReturn(true);

        when(weeklyScheduleRepository.findByClassroom_Id(1L))
                .thenReturn(List.of(schedule));

        when(weeklyScheduleMapper.toResponse(schedule))
                .thenReturn(expectedResponse);

        // Act
        List<WeeklyScheduleResponse> result =
                weeklyScheduleService.getSchedules(null, 1L);

        // Assert
        assertEquals(List.of(expectedResponse), result);

        // Kontrollera att schemat hämtas med klassrumsfiltret
        verify(weeklyScheduleRepository)
                .findByClassroom_Id(1L);

        // Kontrollera att alla scheman inte hämtas
        verify(weeklyScheduleRepository, never())
                .findAll();
    }


    // ==================== Filtrering efter klass och klassrum ====================

    @Test
    void getSchedulesShouldFilterByClassIdAndClassroomId() {

        // Arrange
        WeeklySchedule schedule = new WeeklySchedule();

        WeeklyScheduleResponse expectedResponse =
                new WeeklyScheduleResponse(
                        1L,
                        1L,
                        "HT25",
                        1L,
                        "Fullstacksalen",
                        1,
                        LocalTime.of(9, 0),
                        LocalTime.of(10, 0),
                        LocalDate.of(2026, 8, 24),
                        LocalDate.of(2027, 6, 1)
                );

        when(schoolClassRepository.existsById(1L))
                .thenReturn(true);

        when(classroomRepository.existsById(1L))
                .thenReturn(true);

        when(weeklyScheduleRepository
                .findBySchoolClass_IdAndClassroom_Id(1L, 1L))
                .thenReturn(List.of(schedule));

        when(weeklyScheduleMapper.toResponse(schedule))
                .thenReturn(expectedResponse);

        // Act
        List<WeeklyScheduleResponse> result =
                weeklyScheduleService.getSchedules(1L, 1L);

        // Assert
        assertEquals(List.of(expectedResponse), result);

        verify(weeklyScheduleRepository)
                .findBySchoolClass_IdAndClassroom_Id(1L, 1L);

        verify(weeklyScheduleRepository, never())
                .findAll();
    }
}

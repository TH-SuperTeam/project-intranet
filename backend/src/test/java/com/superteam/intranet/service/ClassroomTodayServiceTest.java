package com.superteam.intranet.service;

import com.superteam.intranet.dto.ClassroomTodayResponse;
import com.superteam.intranet.model.Classroom;
import com.superteam.intranet.model.ScheduleOverride;
import com.superteam.intranet.model.SchoolClass;
import com.superteam.intranet.model.WeeklySchedule;
import com.superteam.intranet.repository.ClassroomRepository;
import com.superteam.intranet.repository.ScheduleOverrideRepository;
import com.superteam.intranet.repository.WeeklyScheduleRepository;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Sort;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ClassroomTodayServiceTest {

    private final ClassroomRepository classroomRepository =
            mock(ClassroomRepository.class);

    private final WeeklyScheduleRepository weeklyScheduleRepository =
            mock(WeeklyScheduleRepository.class);

    private final ScheduleOverrideRepository scheduleOverrideRepository =
            mock(ScheduleOverrideRepository.class);

    private final Clock clock = Clock.fixed(
            Instant.parse("2026-11-23T09:30:00Z"),
            ZoneId.of("Europe/Stockholm")
    );

    private final ClassroomTodayService classroomTodayService =
            new ClassroomTodayService(
                    classroomRepository,
                    weeklyScheduleRepository,
                    scheduleOverrideRepository,
                    clock
            );

    // Testar att grundschemat används igen när ingen schemaavvikelse gäller idag.
    @Test
    void getTodayShouldReturnBaseScheduleWhenNoOverrideExists() {

        // Arrange
        LocalDate today = LocalDate.of(2026, 11, 23);

        Classroom classroom = mock(Classroom.class);
        when(classroom.getId()).thenReturn(10L);
        when(classroom.getName()).thenReturn("Sal 101");

        SchoolClass schoolClass = mock(SchoolClass.class);
        when(schoolClass.getId()).thenReturn(20L);
        when(schoolClass.getName()).thenReturn("Klass 7A");

        WeeklySchedule schedule = mock(WeeklySchedule.class);
        when(schedule.getId()).thenReturn(30L);
        when(schedule.getClassroom()).thenReturn(classroom);
        when(schedule.getSchoolClass()).thenReturn(schoolClass);
        when(schedule.getStartTime()).thenReturn(LocalTime.of(9, 0));
        when(schedule.getEndTime()).thenReturn(LocalTime.of(10, 0));

        when(weeklyScheduleRepository
                .findByWeekdayAndValidFromLessThanEqualAndValidUntilGreaterThanEqual(
                        1, today, today))
                .thenReturn(List.of(schedule));

        // Avvikelsen är borttagen och därför finns ingen avvikelse för idag.
        when(scheduleOverrideRepository
                .findByWeeklySchedule_WeekdayAndValidFromLessThanEqualAndValidUntilGreaterThanEqual(
                        1, today, today))
                .thenReturn(List.of());

        when(classroomRepository.findAll(Sort.by("name")))
                .thenReturn(List.of(classroom));

        // Act
        ClassroomTodayResponse response = classroomTodayService.getToday();

        // Assert
        assertEquals(today, response.date());
        assertEquals(1, response.classrooms().size());

        ClassroomTodayResponse.ClassroomStatus status =
                response.classrooms().get(0);

        assertEquals(10L, status.id());
        assertEquals("Sal 101", status.name());
        assertEquals(1, status.bookings().size());

        assertEquals(LocalTime.of(9, 0), status.bookings().get(0).startTime());
        assertEquals(LocalTime.of(10, 0), status.bookings().get(0).endTime());
    }
}
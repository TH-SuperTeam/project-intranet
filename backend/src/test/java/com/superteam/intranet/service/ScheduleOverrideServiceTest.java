package com.superteam.intranet.service;

import com.superteam.intranet.dto.schedule.ScheduleOverrideRequest;
import com.superteam.intranet.mapper.schedule.ScheduleOverrideMapper;
import com.superteam.intranet.model.schedule.OverrideType;
import com.superteam.intranet.model.schedule.ScheduleOverride;
import com.superteam.intranet.model.schedule.WeeklySchedule;
import com.superteam.intranet.model.classroom.Classroom;
import com.superteam.intranet.repository.classroom.ClassroomRepository;
import com.superteam.intranet.repository.schedule.ScheduleOverrideRepository;
import com.superteam.intranet.repository.schedule.WeeklyScheduleRepository;
import com.superteam.intranet.service.schedule.ScheduleOverrideService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ScheduleOverrideServiceTest {

    @Mock
    private ScheduleOverrideRepository scheduleOverrideRepository;

    @Mock
    private WeeklyScheduleRepository weeklyScheduleRepository;

    @Mock
    private ClassroomRepository classroomRepository;

    @Mock
    private ScheduleOverrideMapper scheduleOverrideMapper;

    @InjectMocks
    private ScheduleOverrideService scheduleOverrideService;


    // ==================== Schemaavvikelser ====================

    // Testar att en ny avvikelse avvisas om samma grundschema
    // redan har en avvikelse under överlappande datum.
    @Test
    void createOverrideShouldThrowConflictWhenDatesOverlap() {

        // Arrange
        WeeklySchedule schedule = mock(WeeklySchedule.class);
        ScheduleOverride existingOverride = mock(ScheduleOverride.class);

        LocalDate validFrom = LocalDate.of(2026, 11, 23);
        LocalDate validUntil = LocalDate.of(2026, 12, 7);

        when(weeklyScheduleRepository.findById(1L))
                .thenReturn(Optional.of(schedule));

        when(schedule.getId()).thenReturn(1L);
        when(schedule.getWeekday()).thenReturn(1);
        when(schedule.getValidFrom())
                .thenReturn(LocalDate.of(2026, 8, 24));
        when(schedule.getValidUntil())
                .thenReturn(LocalDate.of(2027, 6, 1));

        when(scheduleOverrideRepository
                .findByWeeklySchedule_IdAndValidFromLessThanEqualAndValidUntilGreaterThanEqual(
                        1L, validUntil, validFrom))
                .thenReturn(List.of(existingOverride));

        when(existingOverride.getId()).thenReturn(2L);
        when(existingOverride.getValidFrom())
                .thenReturn(LocalDate.of(2026, 11, 23));
        when(existingOverride.getValidUntil())
                .thenReturn(LocalDate.of(2026, 11, 30));


        ScheduleOverrideRequest request = new ScheduleOverrideRequest(
                1L,
                OverrideType.CANCEL,
                null,
                null,
                null,
                validFrom,
                validUntil,
                "Test av överlappande avvikelse"
        );

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> scheduleOverrideService.createOverride(request)
        );

        // Assert
        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());

        verify(scheduleOverrideRepository, never())
                .save(any(ScheduleOverride.class));
    }


    // Testar att angränsande avvikelseperioder tillåts
    // när de inte överlappar på någon faktisk lektionsdag.
    @Test
    void createOverrideShouldAllowAdjacentPeriods() {

        // Arrange
        WeeklySchedule schedule = mock(WeeklySchedule.class);
        ScheduleOverride newOverride = mock(ScheduleOverride.class);

        LocalDate validFrom = LocalDate.of(2026, 12, 1);
        LocalDate validUntil = LocalDate.of(2026, 12, 7);

        when(weeklyScheduleRepository.findById(1L))
                .thenReturn(Optional.of(schedule));

        when(schedule.getId()).thenReturn(1L);
        when(schedule.getWeekday()).thenReturn(1);
        when(schedule.getValidFrom())
                .thenReturn(LocalDate.of(2026, 8, 24));
        when(schedule.getValidUntil())
                .thenReturn(LocalDate.of(2027, 6, 1));

        // Det finns ingen avvikelse som överlappar den nya perioden.
        when(scheduleOverrideRepository
                .findByWeeklySchedule_IdAndValidFromLessThanEqualAndValidUntilGreaterThanEqual(
                        1L, validUntil, validFrom))
                .thenReturn(List.of());

        // Grundschemat är det enda schemat som påverkas.
        when(weeklyScheduleRepository
                .findByWeekdayAndValidFromLessThanEqualAndValidUntilGreaterThanEqual(
                        1, validUntil, validFrom))
                .thenReturn(List.of(schedule));

        // Det finns inga andra aktiva avvikelser för veckodagen.
        when(scheduleOverrideRepository
                .findByWeeklySchedule_WeekdayAndValidFromLessThanEqualAndValidUntilGreaterThanEqual(
                        1, validUntil, validFrom))
                .thenReturn(List.of());

        ScheduleOverrideRequest request = new ScheduleOverrideRequest(
                1L,
                OverrideType.CANCEL,
                null,
                null,
                null,
                validFrom,
                validUntil,
                "Angränsande avvikelseperiod"
        );

        when(scheduleOverrideMapper.toEntity(
                request, schedule, null))
                .thenReturn(newOverride);

        when(scheduleOverrideRepository.save(newOverride))
                .thenReturn(newOverride);

        when(scheduleOverrideMapper.toResponse(newOverride))
                .thenReturn(null);

        // Act
        scheduleOverrideService.createOverride(request);

        // Assert
        verify(scheduleOverrideRepository).save(newOverride);
    }


    // Testar att en avvikelse som orsakar dubbelbokning
    // av ett klassrum ger 409 CONFLICT.
    @Test
    void createOverrideShouldThrowConflictWhenClassroomIsAlreadyBooked() {

        // Arrange
        WeeklySchedule schedule = mock(WeeklySchedule.class);
        WeeklySchedule otherSchedule = mock(WeeklySchedule.class);

        Classroom originalClassroom = mock(Classroom.class);
        Classroom occupiedClassroom = mock(Classroom.class);

        LocalDate validFrom = LocalDate.of(2026, 11, 23);
        LocalDate validUntil = LocalDate.of(2026, 11, 30);

        when(weeklyScheduleRepository.findById(1L))
                .thenReturn(Optional.of(schedule));
        when(schedule.getId()).thenReturn(1L);
        when(schedule.getWeekday()).thenReturn(1);
        when(schedule.getValidFrom())
                .thenReturn(LocalDate.of(2026, 8, 24));
        when(schedule.getValidUntil())
                .thenReturn(LocalDate.of(2027, 6, 1));
        when(schedule.getStartTime()).thenReturn(
                java.time.LocalTime.of(9, 0));
        when(schedule.getEndTime()).thenReturn(
                java.time.LocalTime.of(10, 0));


        when(occupiedClassroom.getId()).thenReturn(20L);

        when(classroomRepository.findById(20L))
                .thenReturn(Optional.of(occupiedClassroom));

        // Ingen befintlig avvikelse överlappar samma grundschema.
        when(scheduleOverrideRepository
                .findByWeeklySchedule_IdAndValidFromLessThanEqualAndValidUntilGreaterThanEqual(
                        1L, validUntil, validFrom))
                .thenReturn(List.of());

        // Det andra grundschemat bokar redan Sal 202
        // under samma tid.
        when(weeklyScheduleRepository
                .findByWeekdayAndValidFromLessThanEqualAndValidUntilGreaterThanEqual(
                        1, validUntil, validFrom))
                .thenReturn(List.of(schedule, otherSchedule));

        when(otherSchedule.getId()).thenReturn(2L);
        when(otherSchedule.getValidFrom())
                .thenReturn(LocalDate.of(2026, 8, 24));
        when(otherSchedule.getValidUntil())
                .thenReturn(LocalDate.of(2027, 6, 1));
        when(otherSchedule.getClassroom()).thenReturn(occupiedClassroom);
        when(otherSchedule.getStartTime()).thenReturn(
                java.time.LocalTime.of(9, 0));
        when(otherSchedule.getEndTime()).thenReturn(
                java.time.LocalTime.of(10, 0));

        when(scheduleOverrideRepository
                .findByWeeklySchedule_WeekdayAndValidFromLessThanEqualAndValidUntilGreaterThanEqual(
                        1, validUntil, validFrom))
                .thenReturn(List.of());

        ScheduleOverrideRequest request = new ScheduleOverrideRequest(
                1L,
                OverrideType.MODIFY,
                20L,
                null,
                null,
                validFrom,
                validUntil,
                "Flytt till redan bokat klassrum"
        );

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> scheduleOverrideService.createOverride(request)
        );

        // Assert
        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());

        verify(scheduleOverrideRepository, never())
                .save(any(ScheduleOverride.class));
    }


    // ==================== Uppdatering av avvikelse ====================

    // Testar att uppdatering av en avvikelse som inte finns ger 404.
    @Test
    void updateOverrideShouldThrowNotFoundWhenOverrideDoesNotExist() {

        // Arrange
        Long overrideId = 99L;

        when(scheduleOverrideRepository.existsById(overrideId))
                .thenReturn(false);

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> scheduleOverrideService.updateOverride(
                        overrideId, null)
        );

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        verify(scheduleOverrideRepository, never())
                .save(any(ScheduleOverride.class));
    }


    // Testar att en befintlig schemaavvikelse uppdateras och sparas.
    @Test
    void updateOverrideShouldUpdateAndSaveExistingOverride() {

        // Arrange
        Long overrideId = 1L;

        ScheduleOverrideRequest request = new ScheduleOverrideRequest(
                1L,
                OverrideType.CANCEL,
                null,
                null,
                null,
                LocalDate.of(2026, 11, 23),
                LocalDate.of(2026, 11, 30),
                "Uppdaterad avvikelse"
        );

        ScheduleOverride updatedOverride = mock(ScheduleOverride.class);
        WeeklySchedule weeklySchedule = mock(WeeklySchedule.class);

        when(scheduleOverrideRepository.existsById(overrideId))
                .thenReturn(true);

        when(weeklyScheduleRepository.findById(1L))
                .thenReturn(Optional.of(weeklySchedule));

        when(weeklySchedule.getId())
                .thenReturn(1L);

        when(weeklySchedule.getWeekday())
                .thenReturn(1);

        when(weeklySchedule.getValidFrom())
                .thenReturn(LocalDate.of(2026, 8, 24));

        when(weeklySchedule.getValidUntil())
                .thenReturn(LocalDate.of(2027, 6, 1));

        when(scheduleOverrideMapper.toEntity(
                eq(request), any(WeeklySchedule.class), isNull()))
                .thenReturn(updatedOverride);

        when(scheduleOverrideRepository.save(updatedOverride))
                .thenReturn(updatedOverride);

        when(scheduleOverrideMapper.toResponse(updatedOverride))
                .thenReturn(null);

        // Act
        scheduleOverrideService.updateOverride(overrideId, request);

        // Assert
        verify(updatedOverride).setId(overrideId);
        verify(scheduleOverrideRepository).save(updatedOverride);
    }


    // ==================== Radering av avvikelse ====================

    // Testar att avvikelsen tas bort och att grundschemat inte påverkas.
    @Test
    void deleteOverrideShouldDeleteOverrideAndKeepWeeklySchedule() {

        // Arrange
        Long overrideId = 1L;

        when(scheduleOverrideRepository.existsById(overrideId))
                .thenReturn(true);

        // Act
        scheduleOverrideService.deleteOverride(overrideId);

        // Assert
        verify(scheduleOverrideRepository).deleteById(overrideId);

        verifyNoInteractions(weeklyScheduleRepository);
    }


    // Testar att radering av en avvikelse som inte finns ger 404.
    @Test
    void deleteOverrideShouldThrowNotFoundWhenOverrideDoesNotExist() {

        // Arrange
        Long overrideId = 99L;

        when(scheduleOverrideRepository.existsById(overrideId))
                .thenReturn(false);

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> scheduleOverrideService.deleteOverride(overrideId)
        );

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        verify(scheduleOverrideRepository, never())
                .deleteById(anyLong());
    }
}
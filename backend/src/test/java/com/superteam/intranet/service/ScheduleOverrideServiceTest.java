package com.superteam.intranet.service;

import com.superteam.intranet.dto.ScheduleOverrideRequest;
import com.superteam.intranet.mapper.ScheduleOverrideMapper;
import com.superteam.intranet.model.OverrideType;
import com.superteam.intranet.model.ScheduleOverride;
import com.superteam.intranet.model.WeeklySchedule;
import com.superteam.intranet.repository.ClassroomRepository;
import com.superteam.intranet.repository.ScheduleOverrideRepository;
import com.superteam.intranet.repository.WeeklyScheduleRepository;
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
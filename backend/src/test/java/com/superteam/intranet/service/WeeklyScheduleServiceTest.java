
package com.superteam.intranet.service;

import com.superteam.intranet.dto.schedule.WeeklyScheduleResponse;
import com.superteam.intranet.dto.schedule.WeeklyScheduleRequest;
import com.superteam.intranet.mapper.schedule.WeeklyScheduleMapper;
import com.superteam.intranet.model.schedule.ScheduleOverride;
import com.superteam.intranet.model.schedule.WeeklySchedule;
import com.superteam.intranet.repository.schedule.ScheduleOverrideRepository;
import com.superteam.intranet.repository.schedule.WeeklyScheduleRepository;
import com.superteam.intranet.service.schedule.WeeklyScheduleService;
import com.superteam.intranet.model.school.SchoolClass;
import com.superteam.intranet.repository.school.SchoolClassRepository;
import com.superteam.intranet.repository.classroom.ClassroomRepository;
import com.superteam.intranet.model.classroom.Classroom;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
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


    //==================== Skapa grundschema ====================
    @Test
    void createScheduleShouldSaveScheduleWhenRequestIsValid() {

        // Arrange
        WeeklyScheduleRequest request = new WeeklyScheduleRequest(
                1L,
                1L,
                1,
                LocalTime.of(9, 0),
                LocalTime.of(10, 0),
                LocalDate.of(2026, 8, 24),
                LocalDate.of(2027, 6, 1)
        );

        SchoolClass schoolClass = mock(SchoolClass.class);
        Classroom classroom = mock(Classroom.class);
        WeeklySchedule schedule = mock(WeeklySchedule.class);

        WeeklyScheduleResponse response = createScheduleResponse();

        when(schoolClassRepository.findById(1L))
                .thenReturn(Optional.of(schoolClass));

        when(classroomRepository.findById(1L))
                .thenReturn(Optional.of(classroom));

        when(classroom.getId()).thenReturn(1L);

        when(weeklyScheduleRepository.findOverlapping(
                1L,
                1,
                LocalTime.of(9, 0),
                LocalTime.of(10, 0),
                LocalDate.of(2026, 8, 24),
                LocalDate.of(2027, 6, 1),
                null
        )).thenReturn(List.of());

        when(weeklyScheduleMapper.toEntity(request, schoolClass, classroom))
                .thenReturn(schedule);

        when(weeklyScheduleRepository.save(schedule))
                .thenReturn(schedule);

        when(weeklyScheduleMapper.toResponse(schedule))
                .thenReturn(response);

        // Act
        WeeklyScheduleResponse result =
                weeklyScheduleService.createSchedule(request);

        // Assert
        assertEquals(response, result);

        verify(weeklyScheduleRepository).save(schedule);
    }



    @Test
    void createScheduleShouldThrowConflictWhenClassroomIsAlreadyBooked() {

        // Arrange
        WeeklyScheduleRequest request = new WeeklyScheduleRequest(
                1L,
                1L,
                1,
                LocalTime.of(9, 0),
                LocalTime.of(10, 0),
                LocalDate.of(2026, 8, 24),
                LocalDate.of(2027, 6, 1)
        );

        SchoolClass schoolClass = mock(SchoolClass.class);
        Classroom classroom = mock(Classroom.class);

        when(schoolClassRepository.findById(1L))
                .thenReturn(Optional.of(schoolClass));

        when(classroomRepository.findById(1L))
                .thenReturn(Optional.of(classroom));

        when(classroom.getId()).thenReturn(1L);

        when(weeklyScheduleRepository.findOverlapping(
                1L,
                1,
                LocalTime.of(9, 0),
                LocalTime.of(10, 0),
                LocalDate.of(2026, 8, 24),
                LocalDate.of(2027, 6, 1),
                null
        )).thenReturn(List.of(mock(WeeklySchedule.class)));

        // Act & Assert
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> weeklyScheduleService.createSchedule(request)
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());

        // Kontrollera att schemat inte sparas vid en konflikt.
        verify(weeklyScheduleRepository, never())
                .save(any(WeeklySchedule.class));
    }


    // ==================== Filtrering ====================

    // Testar att scheman filtreras på klass-ID.
    @Test
    void getSchedulesShouldFilterByClassId() {

        // Arrange
        // Förbered ett schema som ska returneras när vi filtrerar på klassens ID.
        WeeklySchedule schedule = new WeeklySchedule();

        WeeklyScheduleResponse response = createScheduleResponse();

        when(schoolClassRepository.existsById(1L))
                .thenReturn(true);

        when(weeklyScheduleRepository.findBySchoolClass_Id(1L))
                .thenReturn(List.of(schedule));

        when(weeklyScheduleMapper.toResponse(schedule))
                .thenReturn(response);

        // Act
        List<WeeklyScheduleResponse> result =
                weeklyScheduleService.getSchedules(1L, null);

        // Assert
        assertEquals(List.of(response), result);

        // Kontrollera att filtreringen görs i repositoryt
        // och att alla scheman inte hämtas.
        verify(weeklyScheduleRepository)
                .findBySchoolClass_Id(1L);

        verify(weeklyScheduleRepository, never())
                .findAll();
    }


    // Testar att scheman filtreras på klassrums-ID.
    @Test
    void getSchedulesShouldFilterByClassroomId() {

        // Arrange
        WeeklySchedule schedule = new WeeklySchedule();

        WeeklyScheduleResponse response = createScheduleResponse();

        when(classroomRepository.existsById(1L))
                .thenReturn(true);

        when(weeklyScheduleRepository.findByClassroom_Id(1L))
                .thenReturn(List.of(schedule));

        when(weeklyScheduleMapper.toResponse(schedule))
                .thenReturn(response);

        // Act
        List<WeeklyScheduleResponse> result =
                weeklyScheduleService.getSchedules(null, 1L);

        // Assert
        assertEquals(List.of(response), result);

        // Kontrollera att schemat hämtas med klassrumsfiltret
        verify(weeklyScheduleRepository)
                .findByClassroom_Id(1L);

        // Kontrollera att alla scheman inte hämtas
        verify(weeklyScheduleRepository, never())
                .findAll();
    }


    // Testar att scheman filtreras på både klass-ID och klassrums-ID.
    @Test
    void getSchedulesShouldFilterByClassIdAndClassroomId() {

        // Arrange
        WeeklySchedule schedule = new WeeklySchedule();

        WeeklyScheduleResponse response = createScheduleResponse();

        when(schoolClassRepository.existsById(1L))
                .thenReturn(true);

        when(classroomRepository.existsById(1L))
                .thenReturn(true);

        when(weeklyScheduleRepository
                .findBySchoolClass_IdAndClassroom_Id(1L, 1L))
                .thenReturn(List.of(schedule));

        when(weeklyScheduleMapper.toResponse(schedule))
                .thenReturn(response);

        // Act
        List<WeeklyScheduleResponse> result =
                weeklyScheduleService.getSchedules(1L, 1L);

        // Assert
        assertEquals(List.of(response), result);

        verify(weeklyScheduleRepository)
                .findBySchoolClass_IdAndClassroom_Id(1L, 1L);

        verify(weeklyScheduleRepository, never())
                .findAll();
    }


    // Testar att alla scheman hämtas när inga filter anges.
    @Test
    void getSchedulesShouldReturnAllSchedulesWhenNoFiltersAreProvided() {

        // Arrange
        WeeklySchedule schedule = new WeeklySchedule();

        WeeklyScheduleResponse response = createScheduleResponse();

        when(weeklyScheduleRepository.findAll())
                .thenReturn(List.of(schedule));

        when(weeklyScheduleMapper.toResponse(schedule))
                .thenReturn(response);

        // Act
        List<WeeklyScheduleResponse> result =
                weeklyScheduleService.getSchedules(null, null);

        // Assert
        assertEquals(List.of(response), result);

        // Kontrollera att alla scheman hämtas.
        verify(weeklyScheduleRepository).findAll();
    }


    // ==================== Validering ====================

    // Testar att ett klass-ID på 0 ger BAD_REQUEST.
    @Test
    void getSchedulesShouldThrowBadRequestWhenClassIdIsZero() {

        // Act & Assert
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> weeklyScheduleService.getSchedules(0L, null)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
    }


    // Testar att ett klass-ID som inte finns ger NOT_FOUND.
    @Test
    void getSchedulesShouldThrowNotFoundWhenClassIdDoesNotExist() {

        // Arrange
        // Simulera att klassen med ID 99 inte finns i databasen.
        when(schoolClassRepository.existsById(99L))
                .thenReturn(false);

        // Act & Assert
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> weeklyScheduleService.getSchedules(99L, null)
        );

        // Kontrollera att tjänsten returnerar 404 NOT_FOUND.
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        // Kontrollera att inga scheman hämtas när klassen saknas.
        verifyNoInteractions(weeklyScheduleRepository);
    }


    // Testar att ett klassrums-ID på 0 ger BAD_REQUEST.
    @Test
    void getSchedulesShouldThrowBadRequestWhenClassroomIdIsZero() {

        // Act & Assert
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> weeklyScheduleService.getSchedules(null, 0L)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
    }


    // Testar att ett klassrums-ID som inte finns ger NOT_FOUND.
    @Test
    void getSchedulesShouldThrowNotFoundWhenClassroomIdDoesNotExist() {

        // Arrange
        // Simulera att klassrummet med ID 99 inte finns i databasen.
        when(classroomRepository.existsById(99L))
                .thenReturn(false);

        // Act & Assert
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> weeklyScheduleService.getSchedules(null, 99L)
        );

        // Kontrollera att tjänsten returnerar 404 NOT_FOUND.
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        // Kontrollera att inga scheman hämtas när klassrummet saknas.
        verifyNoInteractions(weeklyScheduleRepository);
    }


    // Testar att ett negativt klassrums-ID ger BAD_REQUEST.
    @Test
    void getSchedulesShouldThrowBadRequestWhenClassroomIdIsNegative() {

        // Act & Assert
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> weeklyScheduleService.getSchedules(null, -1L)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
    }


    // Testar att ett negativt klass-ID ger BAD_REQUEST.
    @Test
    void getSchedulesShouldThrowBadRequestWhenClassIdIsNegative() {

        // Act & Assert
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> weeklyScheduleService.getSchedules(-1L, null)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
    }


    // Testar att ett schema med sluttid före starttid avvisas.
    @Test
    void createScheduleShouldThrowExceptionWhenEndTimeIsBeforeStartTime() {

        // Arrange
        WeeklyScheduleRequest request = new WeeklyScheduleRequest(
                1L,
                1L,
                1,
                LocalTime.of(10, 0),
                LocalTime.of(9, 0),
                LocalDate.of(2026, 8, 24),
                LocalDate.of(2027, 6, 1)
        );

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> weeklyScheduleService.createSchedule(request)
        );

        assertEquals(
                "Sluttiden måste vara efter starttiden",
                exception.getMessage()
        );

        // Kontrollera att schemat inte sparas när tiderna är ogiltiga.
        verifyNoInteractions(weeklyScheduleRepository);
    }


    // Testar att ett schema med slutdatum före startdatum avvisas.
    @Test
    void createScheduleShouldThrowExceptionWhenEndDateIsBeforeStartDate() {

        // Arrange
        WeeklyScheduleRequest request = new WeeklyScheduleRequest(
                1L,
                1L,
                1,
                LocalTime.of(9, 0),
                LocalTime.of(10, 0),
                LocalDate.of(2027, 8, 24),
                LocalDate.of(2027, 6, 1)
        );

        // Act & Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> weeklyScheduleService.createSchedule(request)
        );

        // Kontrollera att schemat inte sparas när perioden är ogiltig.
        verifyNoInteractions(weeklyScheduleRepository);
    }


    // Testar att ett schema med klass som inte finns ger NOT_FOUND.
    @Test
    void createScheduleShouldThrowNotFoundWhenClassDoesNotExist() {

        // Arrange
        WeeklyScheduleRequest request = new WeeklyScheduleRequest(
                99L,
                1L,
                1,
                LocalTime.of(9, 0),
                LocalTime.of(10, 0),
                LocalDate.of(2026, 8, 24),
                LocalDate.of(2027, 6, 1)
        );

        when(schoolClassRepository.findById(99L))
                .thenReturn(Optional.empty());

        // Act & Assert
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> weeklyScheduleService.createSchedule(request)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        // Kontrollera att schemat inte sparas.
        verify(weeklyScheduleRepository, never())
                .save(any(WeeklySchedule.class));
    }


    // Testar att ett schema med klassrum som inte finns ger NOT_FOUND.
    @Test
    void createScheduleShouldThrowNotFoundWhenClassroomDoesNotExist() {

        // Arrange
        WeeklyScheduleRequest request = new WeeklyScheduleRequest(
                1L,
                99L,
                1,
                LocalTime.of(9, 0),
                LocalTime.of(10, 0),
                LocalDate.of(2026, 8, 24),
                LocalDate.of(2027, 6, 1)
        );

        // Klassen finns.
        when(schoolClassRepository.findById(1L))
                .thenReturn(Optional.of(mock(SchoolClass.class)));

        // Klassrummet med ID 99 finns inte.
        when(classroomRepository.findById(99L))
                .thenReturn(Optional.empty());

        // Act & Assert
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> weeklyScheduleService.createSchedule(request)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        // Kontrollera att schemat inte sparas.
        verify(weeklyScheduleRepository, never())
                .save(any(WeeklySchedule.class));
    }


    // ==================== Sortering ====================

    // Testar att scheman sorteras efter veckodag och starttid.
    @Test
    void getSchedulesShouldSortByWeekdayAndStartTime() {

        // Arrange
        WeeklySchedule tuesdayEarly = mock(WeeklySchedule.class);
        WeeklySchedule mondayLate = mock(WeeklySchedule.class);
        WeeklySchedule mondayEarly = mock(WeeklySchedule.class);

        when(tuesdayEarly.getWeekday()).thenReturn(2);

        when(mondayLate.getWeekday()).thenReturn(1);
        when(mondayLate.getStartTime()).thenReturn(LocalTime.of(10, 0));

        when(mondayEarly.getWeekday()).thenReturn(1);
        when(mondayEarly.getStartTime()).thenReturn(LocalTime.of(9, 0));

        WeeklyScheduleResponse tuesdayResponse =
                new WeeklyScheduleResponse(
                        3L, 1L, "HT25", 1L, "Fullstacksalen", 2,
                        LocalTime.of(8, 0), LocalTime.of(9, 0),
                        LocalDate.of(2026, 8, 24), LocalDate.of(2027, 6, 1)
                );

        WeeklyScheduleResponse mondayLateResponse =
                new WeeklyScheduleResponse(
                        2L, 1L, "HT25", 1L, "Fullstacksalen", 1,
                        LocalTime.of(10, 0), LocalTime.of(11, 0),
                        LocalDate.of(2026, 8, 24), LocalDate.of(2027, 6, 1)
                );

        WeeklyScheduleResponse mondayEarlyResponse =
                new WeeklyScheduleResponse(
                        1L, 1L, "HT25", 1L, "Fullstacksalen", 1,
                        LocalTime.of(9, 0), LocalTime.of(10, 0),
                        LocalDate.of(2026, 8, 24), LocalDate.of(2027, 6, 1)
                );

        // Repositoryt returnerar scheman i osorterad ordning.
        when(weeklyScheduleRepository.findAll())
                .thenReturn(List.of(tuesdayEarly, mondayLate, mondayEarly));

        when(weeklyScheduleMapper.toResponse(tuesdayEarly))
                .thenReturn(tuesdayResponse);

        when(weeklyScheduleMapper.toResponse(mondayLate))
                .thenReturn(mondayLateResponse);

        when(weeklyScheduleMapper.toResponse(mondayEarly))
                .thenReturn(mondayEarlyResponse);

        // Act
        List<WeeklyScheduleResponse> result =
                weeklyScheduleService.getSchedules(null, null);

        // Assert
        assertEquals(
                List.of(mondayEarlyResponse, mondayLateResponse, tuesdayResponse),
                result
        );
    }


    // ==================== Radering ====================

    // Testar att avvikelser raderas innan grundschemat tas bort.
    @Test
    void deleteScheduleShouldDeleteOverridesBeforeDeletingSchedule() {

        // Arrange
        WeeklySchedule schedule = mock(WeeklySchedule.class);
        ScheduleOverride override = mock(ScheduleOverride.class);

        List<ScheduleOverride> overrides = List.of(override);

        when(weeklyScheduleRepository.findById(1L))
                .thenReturn(Optional.of(schedule));

        when(scheduleOverrideRepository.findByWeeklySchedule_Id(1L))
                .thenReturn(overrides);

        InOrder inOrder = inOrder(
                weeklyScheduleRepository,
                scheduleOverrideRepository
        );

        // Act
        weeklyScheduleService.deleteSchedule(1L);

        // Assert
        inOrder.verify(weeklyScheduleRepository).findById(1L);
        inOrder.verify(scheduleOverrideRepository)
                .findByWeeklySchedule_Id(1L);
        inOrder.verify(scheduleOverrideRepository).deleteAll(overrides);
        inOrder.verify(scheduleOverrideRepository).flush();
        inOrder.verify(weeklyScheduleRepository).delete(schedule);
    }

    // Testar om schemat inte finns ska service-metoden kasta 404 NOT_FOUND
    @Test
    void deleteScheduleShouldThrowNotFoundWhenScheduleDoesNotExist() {

        // Arrange
        when(weeklyScheduleRepository.findById(99L))
                .thenReturn(Optional.empty());

        // Act & Assert
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> weeklyScheduleService.deleteSchedule(99L)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        // Kontrollera att inga avvikelser raderas
        verifyNoInteractions(scheduleOverrideRepository);

        // Kontrollera att inget schema raderas
        verify(weeklyScheduleRepository, never())
                .delete(any(WeeklySchedule.class));
    }


    // ==================== Helper ====================

    private WeeklyScheduleResponse createScheduleResponse() {
        return new WeeklyScheduleResponse(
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
    }
}

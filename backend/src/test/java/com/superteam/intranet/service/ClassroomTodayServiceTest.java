
package com.superteam.intranet.service;

import com.superteam.intranet.dto.classroom.ClassroomTodayResponse;
import com.superteam.intranet.model.classroom.Classroom;
import com.superteam.intranet.model.schedule.ScheduleOverride;
import com.superteam.intranet.model.schedule.OverrideType;
import com.superteam.intranet.model.schedule.WeeklySchedule;
import com.superteam.intranet.model.school.Program;
import com.superteam.intranet.model.school.School;
import com.superteam.intranet.model.school.SchoolClass;
import com.superteam.intranet.model.school.SchoolName;
import com.superteam.intranet.repository.classroom.ClassroomRepository;
import com.superteam.intranet.repository.schedule.ScheduleOverrideRepository;
import com.superteam.intranet.repository.schedule.WeeklyScheduleRepository;
import com.superteam.intranet.service.classroom.ClassroomTodayService;
import com.superteam.intranet.dto.classroom.ClassroomAvailability;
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
            Instant.parse("2026-11-23T08:30:00Z"),
            ZoneId.of("Europe/Stockholm")
    );

    private final ClassroomTodayService classroomTodayService =
            new ClassroomTodayService(
                    classroomRepository,
                    weeklyScheduleRepository,
                    scheduleOverrideRepository,
                    clock
            );

    // ==================== Grundschema ====================

    // Testar att grundschemat används igen när ingen schemaavvikelse gäller idag.
    @Test
    void getTodayShouldReturnBaseScheduleWhenNoOverrideExists() {

        // Arrange
        LocalDate today = LocalDate.of(2026, 11, 23);

        Classroom classroom = mock(Classroom.class);
        when(classroom.getId()).thenReturn(10L);
        when(classroom.getName()).thenReturn("Sal 101");

        SchoolClass schoolClass = createSchoolClass();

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

        assertEquals("Klass 7A", status.bookings().get(0).className());
        assertEquals("Teknikprogrammet", status.bookings().get(0).programName());
        assertEquals(SchoolName.TH, status.bookings().get(0).school());
    }


    // Testar att alla klassrum returneras, även klassrum utan lektioner.
    @Test
    void getTodayShouldReturnAllClassroomsIncludingThoseWithoutBookings() {

        // Arrange
        LocalDate today = LocalDate.of(2026, 11, 23);

        Classroom bookedClassroom = mock(Classroom.class);
        when(bookedClassroom.getId()).thenReturn(10L);
        when(bookedClassroom.getName()).thenReturn("Sal 101");

        Classroom emptyClassroom = mock(Classroom.class);
        when(emptyClassroom.getId()).thenReturn(11L);
        when(emptyClassroom.getName()).thenReturn("Sal 202");

        SchoolClass schoolClass = createSchoolClass();

        WeeklySchedule schedule = mock(WeeklySchedule.class);
        when(schedule.getId()).thenReturn(30L);
        when(schedule.getClassroom()).thenReturn(bookedClassroom);
        when(schedule.getSchoolClass()).thenReturn(schoolClass);
        when(schedule.getStartTime()).thenReturn(LocalTime.of(11, 0));
        when(schedule.getEndTime()).thenReturn(LocalTime.of(12, 0));

        when(weeklyScheduleRepository
                .findByWeekdayAndValidFromLessThanEqualAndValidUntilGreaterThanEqual(
                        1, today, today))
                .thenReturn(List.of(schedule));

        when(scheduleOverrideRepository
                .findByWeeklySchedule_WeekdayAndValidFromLessThanEqualAndValidUntilGreaterThanEqual(
                        1, today, today))
                .thenReturn(List.of());

        // Repositoryt returnerar båda klassrummen.
        when(classroomRepository.findAll(Sort.by("name")))
                .thenReturn(List.of(bookedClassroom, emptyClassroom));

        // Act
        ClassroomTodayResponse response = classroomTodayService.getToday();

        // Assert
        assertEquals(today, response.date());
        assertEquals(2, response.classrooms().size());

        // Klassrummet med en schemalagd lektion.
        ClassroomTodayResponse.ClassroomStatus bookedStatus =
                response.classrooms().get(0);

        assertEquals(10L, bookedStatus.id());
        assertEquals("Sal 101", bookedStatus.name());
        assertEquals(1, bookedStatus.bookings().size());

        // Klassrummet utan någon lektion ska också returneras.
        ClassroomTodayResponse.ClassroomStatus emptyStatus =
                response.classrooms().get(1);

        assertEquals(11L, emptyStatus.id());
        assertEquals("Sal 202", emptyStatus.name());
        assertTrue(emptyStatus.bookings().isEmpty());
    }


    // Testar att grundschemat används när ingen schemaavvikelse
    // har börjat gälla för dagens datum.
    @Test
    void getTodayShouldReturnBaseScheduleBeforeOverridePeriodStarts() {

        // Arrange
        LocalDate today = LocalDate.of(2026, 11, 23);

        Classroom classroom = mock(Classroom.class);
        when(classroom.getId()).thenReturn(10L);
        when(classroom.getName()).thenReturn("Sal 101");

        SchoolClass schoolClass = createSchoolClass();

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

        // Schemaavvikelsen börjar först nästa vecka och gäller därför inte idag.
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

        assertEquals(
                LocalTime.of(9, 0),
                status.bookings().get(0).startTime()
        );

        assertEquals(
                LocalTime.of(10, 0),
                status.bookings().get(0).endTime()
        );
    }


    // ==================== Schemaavvikelser ====================

    // Testar att avvikelsen gäller under hela perioden,
    // inklusive slutdatumet.
    @Test
    void getTodayShouldApplyOverrideOnItsValidUntilDate() {

        // Arrange
        LocalDate today = LocalDate.of(2026, 11, 23);

        Classroom baseClassroom = mock(Classroom.class);
        when(baseClassroom.getId()).thenReturn(10L);
        when(baseClassroom.getName()).thenReturn("Sal 101");

        Classroom overrideClassroom = mock(Classroom.class);
        when(overrideClassroom.getId()).thenReturn(11L);
        when(overrideClassroom.getName()).thenReturn("Sal 202");

        SchoolClass schoolClass = createSchoolClass();

        WeeklySchedule schedule = mock(WeeklySchedule.class);
        when(schedule.getId()).thenReturn(30L);
        when(schedule.getClassroom()).thenReturn(baseClassroom);
        when(schedule.getSchoolClass()).thenReturn(schoolClass);
        when(schedule.getStartTime()).thenReturn(LocalTime.of(9, 0));
        when(schedule.getEndTime()).thenReturn(LocalTime.of(10, 0));

        ScheduleOverride override = mock(ScheduleOverride.class);
        when(override.getWeeklySchedule()).thenReturn(schedule);
        when(override.getOverrideType()).thenReturn(OverrideType.MODIFY);
        when(override.getClassroom()).thenReturn(overrideClassroom);
        when(override.getStartTime()).thenReturn(LocalTime.of(10, 0));
        when(override.getEndTime()).thenReturn(LocalTime.of(11, 0));
        when(override.getValidFrom())
                .thenReturn(LocalDate.of(2026, 11, 16));
        when(override.getValidUntil()).thenReturn(today);

        when(weeklyScheduleRepository
                .findByWeekdayAndValidFromLessThanEqualAndValidUntilGreaterThanEqual(
                        1, today, today))
                .thenReturn(List.of(schedule));

        when(scheduleOverrideRepository
                .findByWeeklySchedule_WeekdayAndValidFromLessThanEqualAndValidUntilGreaterThanEqual(
                        1, today, today))
                .thenReturn(List.of(override));

        when(classroomRepository.findAll(Sort.by("name")))
                .thenReturn(List.of(baseClassroom, overrideClassroom));

        // Act
        ClassroomTodayResponse response = classroomTodayService.getToday();

        // Assert
        ClassroomTodayResponse.ClassroomStatus status =
                response.classrooms().get(1);

        assertEquals(11L, status.id());
        assertEquals(1, status.bookings().size());

        assertEquals(
                LocalTime.of(10, 0),
                status.bookings().get(0).startTime()
        );

        assertEquals(
                LocalTime.of(11, 0),
                status.bookings().get(0).endTime()
        );

        ClassroomTodayResponse.ClassroomStatus baseStatus =
                response.classrooms().get(0);

        assertEquals(10L, baseStatus.id());
        assertTrue(baseStatus.bookings().isEmpty());
    }


    // Testar att en CANCEL-avvikelse tar bort lektionen
// från dagens klassrumsfördelning.
    @Test
    void getTodayShouldNotReturnBookingWhenLessonIsCancelled() {

        // Arrange
        LocalDate today = LocalDate.of(2026, 11, 23);

        Classroom classroom = mock(Classroom.class);
        when(classroom.getId()).thenReturn(10L);
        when(classroom.getName()).thenReturn("Sal 101");

        SchoolClass schoolClass = createSchoolClass();

        WeeklySchedule schedule = mock(WeeklySchedule.class);
        when(schedule.getId()).thenReturn(30L);
        when(schedule.getClassroom()).thenReturn(classroom);
        when(schedule.getSchoolClass()).thenReturn(schoolClass);
        when(schedule.getStartTime()).thenReturn(LocalTime.of(10, 0));
        when(schedule.getEndTime()).thenReturn(LocalTime.of(11, 0));

        ScheduleOverride override = mock(ScheduleOverride.class);
        when(override.getWeeklySchedule()).thenReturn(schedule);
        when(override.getOverrideType()).thenReturn(OverrideType.CANCEL);
        when(override.getValidFrom()).thenReturn(today);
        when(override.getValidUntil()).thenReturn(today);

        when(weeklyScheduleRepository
                .findByWeekdayAndValidFromLessThanEqualAndValidUntilGreaterThanEqual(
                        1, today, today))
                .thenReturn(List.of(schedule));

        when(scheduleOverrideRepository
                .findByWeeklySchedule_WeekdayAndValidFromLessThanEqualAndValidUntilGreaterThanEqual(
                        1, today, today))
                .thenReturn(List.of(override));

        when(classroomRepository.findAll(Sort.by("name")))
                .thenReturn(List.of(classroom));

        // Act
        ClassroomTodayResponse response = classroomTodayService.getToday();

        // Assert
        ClassroomTodayResponse.ClassroomStatus status =
                response.classrooms().get(0);

        assertEquals(10L, status.id());
        assertTrue(status.bookings().isEmpty());
        assertEquals(ClassroomAvailability.FREE, status.status());
    }


    // Testar att ADD_ROOM behåller grundschemats bokning
    // och samtidigt lägger till en bokning i ett extra klassrum.
    @Test
    void getTodayShouldApplyAddRoomOverrideCorrectly() {

        // Arrange
        LocalDate today = LocalDate.of(2026, 11, 23);

        Classroom baseClassroom = mock(Classroom.class);
        when(baseClassroom.getId()).thenReturn(10L);
        when(baseClassroom.getName()).thenReturn("Sal 101");

        Classroom extraClassroom = mock(Classroom.class);
        when(extraClassroom.getId()).thenReturn(11L);
        when(extraClassroom.getName()).thenReturn("Sal 202");

        SchoolClass schoolClass = createSchoolClass();

        WeeklySchedule schedule = mock(WeeklySchedule.class);
        when(schedule.getId()).thenReturn(30L);
        when(schedule.getClassroom()).thenReturn(baseClassroom);
        when(schedule.getSchoolClass()).thenReturn(schoolClass);
        when(schedule.getStartTime()).thenReturn(LocalTime.of(9, 0));
        when(schedule.getEndTime()).thenReturn(LocalTime.of(10, 0));

        ScheduleOverride override = mock(ScheduleOverride.class);
        when(override.getWeeklySchedule()).thenReturn(schedule);
        when(override.getOverrideType()).thenReturn(OverrideType.ADD_ROOM);
        when(override.getClassroom()).thenReturn(extraClassroom);
        when(override.getStartTime()).thenReturn(LocalTime.of(10, 0));
        when(override.getEndTime()).thenReturn(LocalTime.of(11, 0));
        when(override.getValidFrom()).thenReturn(today);
        when(override.getValidUntil()).thenReturn(today);

        when(weeklyScheduleRepository
                .findByWeekdayAndValidFromLessThanEqualAndValidUntilGreaterThanEqual(
                        1, today, today))
                .thenReturn(List.of(schedule));

        when(scheduleOverrideRepository
                .findByWeeklySchedule_WeekdayAndValidFromLessThanEqualAndValidUntilGreaterThanEqual(
                        1, today, today))
                .thenReturn(List.of(override));

        when(classroomRepository.findAll(Sort.by("name")))
                .thenReturn(List.of(baseClassroom, extraClassroom));

        // Act
        ClassroomTodayResponse response = classroomTodayService.getToday();

        // Assert
        ClassroomTodayResponse.ClassroomStatus baseStatus =
                response.classrooms().get(0);

        ClassroomTodayResponse.ClassroomStatus extraStatus =
                response.classrooms().get(1);

        // Grundschemats bokning ska finnas kvar.
        assertEquals(10L, baseStatus.id());
        assertEquals(1, baseStatus.bookings().size());

        assertEquals(
                LocalTime.of(9, 0),
                baseStatus.bookings().get(0).startTime()
        );

        assertEquals(
                LocalTime.of(10, 0),
                baseStatus.bookings().get(0).endTime()
        );

        // Det extra klassrummet ska få en egen bokning.
        assertEquals(11L, extraStatus.id());
        assertEquals(1, extraStatus.bookings().size());

        assertEquals(
                LocalTime.of(10, 0),
                extraStatus.bookings().get(0).startTime()
        );

        assertEquals(
                LocalTime.of(11, 0),
                extraStatus.bookings().get(0).endTime()
        );
    }


    // ==================== Återgång till grundschema ====================

    // Testar att grundschemat gäller igen efter att avvikelsens
    // giltighetsperiod har upphört.
    @Test
    void getTodayShouldReturnBaseScheduleAfterOverridePeriodHasEnded() {

        // Arrange
        LocalDate today = LocalDate.of(2026, 11, 30);

        Clock testClock = Clock.fixed(
                Instant.parse("2026-11-30T08:30:00Z"),
                ZoneId.of("Europe/Stockholm")
        );

        ClassroomTodayService service = new ClassroomTodayService(
                classroomRepository,
                weeklyScheduleRepository,
                scheduleOverrideRepository,
                testClock
        );

        Classroom classroom = mock(Classroom.class);
        when(classroom.getId()).thenReturn(10L);
        when(classroom.getName()).thenReturn("Sal 101");

        SchoolClass schoolClass = createSchoolClass();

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

        // Avvikelsen upphörde den 23 november.
        // Den gäller därför inte längre den 30 november.
        when(scheduleOverrideRepository
                .findByWeeklySchedule_WeekdayAndValidFromLessThanEqualAndValidUntilGreaterThanEqual(
                        1, today, today))
                .thenReturn(List.of());

        when(classroomRepository.findAll(Sort.by("name")))
                .thenReturn(List.of(classroom));

        // Act
        ClassroomTodayResponse response = service.getToday();

        // Assert
        assertEquals(today, response.date());
        assertEquals(1, response.classrooms().size());

        ClassroomTodayResponse.ClassroomStatus status =
                response.classrooms().get(0);

        assertEquals(10L, status.id());
        assertEquals("Sal 101", status.name());
        assertEquals(1, status.bookings().size());

        assertEquals(
                LocalTime.of(9, 0),
                status.bookings().get(0).startTime()
        );

        assertEquals(
                LocalTime.of(10, 0),
                status.bookings().get(0).endTime()
        );
    }


    // ==================== Klassrumsstatus ====================

    // Testar att klassrum får rätt status beroende på aktuell tid.
    @Test
    void getTodayShouldReturnCorrectStatusForOccupiedAndFreeClassrooms() {

        // Arrange
        LocalDate today = LocalDate.of(2026, 11, 23);
        Clock testClock = Clock.fixed(
                Instant.parse("2026-11-23T09:30:00Z"),
                ZoneId.of("Europe/Stockholm")
        );

        ClassroomTodayService service = new ClassroomTodayService(
                classroomRepository,
                weeklyScheduleRepository,
                scheduleOverrideRepository,
                testClock
        );

        Classroom occupiedClassroom = mock(Classroom.class);
        when(occupiedClassroom.getId()).thenReturn(10L);
        when(occupiedClassroom.getName()).thenReturn("Sal 101");

        Classroom freeClassroom = mock(Classroom.class);
        when(freeClassroom.getId()).thenReturn(11L);
        when(freeClassroom.getName()).thenReturn("Sal 202");

        SchoolClass schoolClass = createSchoolClass();

        WeeklySchedule schedule = mock(WeeklySchedule.class);
        when(schedule.getId()).thenReturn(30L);
        when(schedule.getClassroom()).thenReturn(occupiedClassroom);
        when(schedule.getSchoolClass()).thenReturn(schoolClass);
        when(schedule.getStartTime()).thenReturn(LocalTime.of(10, 0));
        when(schedule.getEndTime()).thenReturn(LocalTime.of(11, 0));

        when(weeklyScheduleRepository
                .findByWeekdayAndValidFromLessThanEqualAndValidUntilGreaterThanEqual(
                        1, today, today))
                .thenReturn(List.of(schedule));

        when(scheduleOverrideRepository
                .findByWeeklySchedule_WeekdayAndValidFromLessThanEqualAndValidUntilGreaterThanEqual(
                        1, today, today))
                .thenReturn(List.of());

        when(classroomRepository.findAll(Sort.by("name")))
                .thenReturn(List.of(occupiedClassroom, freeClassroom));

        // Act
        ClassroomTodayResponse response = service.getToday();

        // Assert
        assertEquals(2, response.classrooms().size());

        ClassroomTodayResponse.ClassroomStatus occupiedStatus =
                response.classrooms().get(0);

        ClassroomTodayResponse.ClassroomStatus freeStatus =
                response.classrooms().get(1);

        // Klockan är 10:30 och lektionen pågår mellan 10:00 och 11:00.
        assertEquals(ClassroomAvailability.OCCUPIED, occupiedStatus.status());

        // Det andra klassrummet har ingen pågående lektion.
        assertEquals(ClassroomAvailability.FREE, freeStatus.status());
    }


    @Test
    void getTodayShouldReturnOccupiedWhenLessonStarts() {

        // Arrange
        LocalDate today = LocalDate.of(2026, 11, 23);

        Clock testClock = Clock.fixed(
                Instant.parse("2026-11-23T09:00:00Z"),
                ZoneId.of("Europe/Stockholm")
        );

        ClassroomTodayService service = new ClassroomTodayService(
                classroomRepository,
                weeklyScheduleRepository,
                scheduleOverrideRepository,
                testClock
        );

        Classroom classroom = mock(Classroom.class);
        when(classroom.getId()).thenReturn(10L);
        when(classroom.getName()).thenReturn("Sal 101");

        School school = new School();
        school.setName(SchoolName.TH);

        Program program = mock(Program.class);
        when(program.getName()).thenReturn("Teknikprogrammet");
        when(program.getSchool()).thenReturn(school);

        SchoolClass schoolClass = mock(SchoolClass.class);
        when(schoolClass.getId()).thenReturn(20L);
        when(schoolClass.getName()).thenReturn("Klass 7A");
        when(schoolClass.getProgram()).thenReturn(program);

        WeeklySchedule schedule = mock(WeeklySchedule.class);
        when(schedule.getId()).thenReturn(30L);
        when(schedule.getClassroom()).thenReturn(classroom);
        when(schedule.getSchoolClass()).thenReturn(schoolClass);
        when(schedule.getStartTime()).thenReturn(LocalTime.of(10, 0));
        when(schedule.getEndTime()).thenReturn(LocalTime.of(11, 0));

        when(weeklyScheduleRepository
                .findByWeekdayAndValidFromLessThanEqualAndValidUntilGreaterThanEqual(
                        1, today, today))
                .thenReturn(List.of(schedule));

        when(scheduleOverrideRepository
                .findByWeeklySchedule_WeekdayAndValidFromLessThanEqualAndValidUntilGreaterThanEqual(
                        1, today, today))
                .thenReturn(List.of());

        when(classroomRepository.findAll(Sort.by("name")))
                .thenReturn(List.of(classroom));

        // Act
        ClassroomTodayResponse response = service.getToday();

        // Assert
        ClassroomTodayResponse.ClassroomStatus status =
                response.classrooms().get(0);

        assertEquals(ClassroomAvailability.OCCUPIED, status.status());
    }


    @Test
    void getTodayShouldReturnFreeWhenLessonEnds() {

        // Arrange
        LocalDate today = LocalDate.of(2026, 11, 23);

        Clock testClock = Clock.fixed(
                Instant.parse("2026-11-23T10:00:00Z"),
                ZoneId.of("Europe/Stockholm")
        );

        ClassroomTodayService service = new ClassroomTodayService(
                classroomRepository,
                weeklyScheduleRepository,
                scheduleOverrideRepository,
                testClock
        );

        Classroom classroom = mock(Classroom.class);
        when(classroom.getId()).thenReturn(10L);
        when(classroom.getName()).thenReturn("Sal 101");

        School school = new School();
        school.setName(SchoolName.TH);

        Program program = mock(Program.class);
        when(program.getName()).thenReturn("Teknikprogrammet");
        when(program.getSchool()).thenReturn(school);

        SchoolClass schoolClass = mock(SchoolClass.class);
        when(schoolClass.getId()).thenReturn(20L);
        when(schoolClass.getName()).thenReturn("Klass 7A");
        when(schoolClass.getProgram()).thenReturn(program);

        WeeklySchedule schedule = mock(WeeklySchedule.class);
        when(schedule.getId()).thenReturn(30L);
        when(schedule.getClassroom()).thenReturn(classroom);
        when(schedule.getSchoolClass()).thenReturn(schoolClass);
        when(schedule.getStartTime()).thenReturn(LocalTime.of(10, 0));
        when(schedule.getEndTime()).thenReturn(LocalTime.of(11, 0));

        when(weeklyScheduleRepository
                .findByWeekdayAndValidFromLessThanEqualAndValidUntilGreaterThanEqual(
                        1, today, today))
                .thenReturn(List.of(schedule));

        when(scheduleOverrideRepository
                .findByWeeklySchedule_WeekdayAndValidFromLessThanEqualAndValidUntilGreaterThanEqual(
                        1, today, today))
                .thenReturn(List.of());

        when(classroomRepository.findAll(Sort.by("name")))
                .thenReturn(List.of(classroom));

        // Act
        ClassroomTodayResponse response = service.getToday();

        // Assert
        ClassroomTodayResponse.ClassroomStatus status =
                response.classrooms().get(0);

        assertEquals(ClassroomAvailability.FREE, status.status());
    }


    // ==================== Helper ====================

    // Skapar en klass med tillhörande program och skola.
    private SchoolClass createSchoolClass() {

        School school = new School();
        school.setName(SchoolName.TH);

        Program program = new Program();
        program.setName("Teknikprogrammet");
        program.setSchool(school);

        SchoolClass schoolClass = mock(SchoolClass.class);
        when(schoolClass.getId()).thenReturn(20L);
        when(schoolClass.getName()).thenReturn("Klass 7A");
        when(schoolClass.getProgram()).thenReturn(program);

        return schoolClass;
    }

}

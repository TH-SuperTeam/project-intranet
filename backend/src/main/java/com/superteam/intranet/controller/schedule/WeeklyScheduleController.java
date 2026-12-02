package com.superteam.intranet.controller.schedule;

import com.superteam.intranet.dto.schedule.WeeklyScheduleRequest;
import com.superteam.intranet.dto.schedule.WeeklyScheduleResponse;
import com.superteam.intranet.service.schedule.WeeklyScheduleService;
import com.superteam.intranet.service.user.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/weekly-schedules")
public class WeeklyScheduleController {

    private final WeeklyScheduleService weeklyScheduleService;

    public WeeklyScheduleController(
            WeeklyScheduleService weeklyScheduleService) {
        this.weeklyScheduleService = weeklyScheduleService;
    }
    // Skapar en schemapost.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public WeeklyScheduleResponse createSchedule(
            @Valid @RequestBody WeeklyScheduleRequest request
            ) {

                return weeklyScheduleService.createSchedule(request);
    }
    // Hämtar schemaposter, valfritt filtrerade på klass och klassrum.
    @GetMapping
    public List<WeeklyScheduleResponse> getSchedules(
            @RequestParam(required = false) Long classId,
            @RequestParam(required = false) Long classroomId) {

        return weeklyScheduleService.getSchedules(classId, classroomId);
    }
    // Uppdaterar en schemapost.
    @PutMapping("/{id}")
    public WeeklyScheduleResponse updateSchedule(
            @PathVariable Long id,
            @Valid @RequestBody WeeklyScheduleRequest request
            ) {

        return weeklyScheduleService.updateSchedule(id, request);
    }
    // Tar bort en schemapost..
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSchedule(
            @PathVariable Long id
            ) {

        weeklyScheduleService.deleteSchedule(id);
    }

}
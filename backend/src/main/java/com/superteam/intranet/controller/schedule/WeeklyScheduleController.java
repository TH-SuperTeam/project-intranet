package com.superteam.intranet.controller.schedule;

import com.superteam.intranet.dto.user.shared.UserResponse;
import com.superteam.intranet.dto.schedule.WeeklyScheduleRequest;
import com.superteam.intranet.dto.schedule.WeeklyScheduleResponse;
import com.superteam.intranet.service.schedule.WeeklyScheduleService;
import com.superteam.intranet.service.user.UserService;
import com.superteam.intranet.model.user.UserType;
import com.superteam.intranet.model.user.AccessRole;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.core.Authentication;

import java.util.List;

@RestController
@RequestMapping("/api/weekly-schedules")
public class WeeklyScheduleController {

    private final WeeklyScheduleService weeklyScheduleService;
    private final UserService userService;

    public WeeklyScheduleController(WeeklyScheduleService weeklyScheduleService, UserService userService) {
        this.weeklyScheduleService = weeklyScheduleService;
        this.userService = userService;
    }
    // Skapar en schemapost efter behörighetskontroll.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public WeeklyScheduleResponse createSchedule(
            @Valid @RequestBody WeeklyScheduleRequest request,
            Authentication authentication) {

        checkSchedulePermission(authentication);

        return weeklyScheduleService.createSchedule(request);
    }
    // Hämtar schemaposter, valfritt filtrerade på klass och klassrum.
    @GetMapping
    public List<WeeklyScheduleResponse> getSchedules(
            @RequestParam(required = false) Long classId,
            @RequestParam(required = false) Long classroomId) {

        return weeklyScheduleService.getSchedules(classId, classroomId);
    }
    // Uppdaterar en schemapost efter behörighetskontroll.
    @PutMapping("/{id}")
    public WeeklyScheduleResponse updateSchedule(
            @PathVariable Long id,
            @Valid @RequestBody WeeklyScheduleRequest request,
            Authentication authentication) {

        checkSchedulePermission(authentication);

        return weeklyScheduleService.updateSchedule(id, request);
    }
    // Tar bort en schemapost efter behörighetskontroll.
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSchedule(
            @PathVariable Long id,
            Authentication authentication) {

        checkSchedulePermission(authentication);

        weeklyScheduleService.deleteSchedule(id);
    }


    // Hjälpfunktion som kontrollerar behörigheten
    private void checkSchedulePermission(Authentication authentication) {

        Long userId = (Long) authentication.getPrincipal();

        UserResponse user = userService.getUserById(userId);

        if (user.userType() != UserType.TEACHER
                && user.accessRole() != AccessRole.ADMIN) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Du har inte behörighet att administrera schemat"
            );
        }
    }
}
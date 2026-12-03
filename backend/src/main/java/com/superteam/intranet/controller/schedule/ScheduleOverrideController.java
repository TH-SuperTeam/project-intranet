package com.superteam.intranet.controller.schedule;

import com.superteam.intranet.dto.schedule.ScheduleOverrideRequest;
import com.superteam.intranet.dto.schedule.ScheduleOverrideResponse;
import com.superteam.intranet.service.schedule.ScheduleOverrideService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/schedule-overrides")
public class ScheduleOverrideController {
    private final ScheduleOverrideService scheduleOverrideService;

    public ScheduleOverrideController(
            ScheduleOverrideService scheduleOverrideService) {
        this.scheduleOverrideService = scheduleOverrideService;
    }
    // Hämtar alla schemaändringar.
    @GetMapping
    public List<ScheduleOverrideResponse> getAllOverrides() {
        return scheduleOverrideService.getAllOverrides();
    }
    // Skapar en schemaändring.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ScheduleOverrideResponse createOverride(
            @Valid @RequestBody ScheduleOverrideRequest request) {

        return scheduleOverrideService.createOverride(request);
    }
    // Uppdaterar en schemaändring via dess ID.
    @PutMapping("/{id}")
    public ScheduleOverrideResponse updateOverride(
            @PathVariable Long id,
            @Valid @RequestBody ScheduleOverrideRequest request) {
        return scheduleOverrideService.updateOverride(id, request);
    }
    // Tar bort en schemaändring.
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteOverride(@PathVariable Long id) {
        scheduleOverrideService.deleteOverride(id);
    }
}

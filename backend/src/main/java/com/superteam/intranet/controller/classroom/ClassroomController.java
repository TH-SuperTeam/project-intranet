
package com.superteam.intranet.controller.classroom;

import com.superteam.intranet.dto.classroom.ClassroomRequest;
import com.superteam.intranet.dto.classroom.ClassroomResponse;
import com.superteam.intranet.dto.classroom.ClassroomTodayResponse;
import com.superteam.intranet.service.classroom.ClassroomService;

import com.superteam.intranet.service.classroom.ClassroomTodayService;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/classrooms")
public class ClassroomController {

    private final ClassroomService classroomService;
    private final ClassroomTodayService classroomTodayService;

    public ClassroomController(
            ClassroomService classroomService,
            ClassroomTodayService classroomTodayService) {
        this.classroomService = classroomService;
        this.classroomTodayService = classroomTodayService;
    }
    // Hämtar dagens klassrumsfördelning.
    @GetMapping("/today")
    public ClassroomTodayResponse getToday() {
        return classroomTodayService.getToday();
    }
    // Hämtar alla klassrum.
    @GetMapping
    public List<ClassroomResponse> getAllClassrooms() {
        return classroomService.getAllClassrooms();
    }
    // Hämtar ett klassrum via dess ID.
    @GetMapping("/{id}")
    public ClassroomResponse getClassroomById(@PathVariable Long id) {
        return classroomService.getClassroomById(id);
    }
    // Skapar ett klassrum.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClassroomResponse createClassroom(
            @Valid @RequestBody ClassroomRequest request
    ) {
        return classroomService.createClassroom(request);
    }
    // Uppdaterar ett klassrum.
    @PutMapping("/{id}")
    public ClassroomResponse updateClassroom(
            @PathVariable Long id,
            @Valid @RequestBody ClassroomRequest request
    ) {
        return classroomService.updateClassroom(id, request);
    }
    // Tar bort ett klassrum.
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteClassroom(@PathVariable Long id) {
        classroomService.deleteClassroom(id);
    }
}

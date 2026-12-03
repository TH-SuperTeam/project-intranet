
package com.superteam.intranet.controller.school;

import com.superteam.intranet.dto.school.SchoolClassRequest;
import com.superteam.intranet.dto.school.SchoolClassResponse;
import com.superteam.intranet.service.school.SchoolClassService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/classes")
public class SchoolClassController {

    private final SchoolClassService schoolClassService;

    public SchoolClassController(SchoolClassService schoolClassService) {
        this.schoolClassService = schoolClassService;
    }
    // Hämtar klasser, valfritt filtrerade på utbildning och arkiveringsstatus.
    @GetMapping
    public List<SchoolClassResponse> getAllClasses(
            @RequestParam(required = false) Long programId,
            @RequestParam(defaultValue = "false") boolean includeArchived
    ) {
        if (programId != null) {
            return schoolClassService.getClassesByProgramId(
                    programId,
                    includeArchived
            );
        }

        return schoolClassService.getAllClasses(includeArchived);
    }
    // Hämtar en klass via dess ID.
    @GetMapping("/{id}")
    public SchoolClassResponse getClassById(@PathVariable Long id) {
        return schoolClassService.getClassById(id);
    }
    // Skapar en klass.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SchoolClassResponse createClass(
            @Valid @RequestBody SchoolClassRequest request
    ) {
        return schoolClassService.createClass(request);
    }
    // Uppdaterar en klass.
    @PutMapping("/{id}")
    public SchoolClassResponse updateClass(
            @PathVariable Long id,
            @Valid @RequestBody SchoolClassRequest request
    ) {
        return schoolClassService.updateClass(id, request);
    }
    // Arkiverar en klass.
    @PatchMapping("/{id}/archive")
    public SchoolClassResponse archiveClass(@PathVariable Long id) {
        return schoolClassService.archiveClass(id);
    }
    // Återaktiverar en arkiverad klass.
    @PatchMapping("/{id}/restore")
    public SchoolClassResponse restoreClass(@PathVariable Long id) {
        return schoolClassService.restoreClass(id);
    }
    // Tar bort en klass.
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteClass(@PathVariable Long id) {
        schoolClassService.deleteClass(id);
    }
}

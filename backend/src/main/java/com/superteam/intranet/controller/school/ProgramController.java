
package com.superteam.intranet.controller.school;

import com.superteam.intranet.dto.school.ProgramRequest;
import com.superteam.intranet.dto.school.ProgramResponse;
import com.superteam.intranet.service.school.ProgramService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/programs")
public class ProgramController {

    private final ProgramService programService;

    public ProgramController(ProgramService programService) {
        this.programService = programService;
    }
    // Hämtar utbildningar och kan även inkludera arkiverade.
    @GetMapping
    public List<ProgramResponse> getAllPrograms(
            @RequestParam(defaultValue = "false") boolean includeArchived
    ) {
        return programService.getAllPrograms(includeArchived);
    }
    // Hämtar en utbildning via dess ID.
    @GetMapping("/{id}")
    public ProgramResponse getProgramById(@PathVariable Long id) {
        return programService.getProgramById(id);
    }
    // Skapar en utbildning.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProgramResponse createProgram(
            @Valid @RequestBody ProgramRequest request
    ) {
        return programService.createProgram(request);
    }
    // Uppdaterar en utbildning.
    @PutMapping("/{id}")
    public ProgramResponse updateProgram(
            @PathVariable Long id,
            @Valid @RequestBody ProgramRequest request
    ) {
        return programService.updateProgram(id, request);
    }
    // Arkiverar en utbildning.
    @PatchMapping("/{id}/archive")
    public ProgramResponse archiveProgram(@PathVariable Long id) {
        return programService.archiveProgram(id);
    }
    // Återaktiverar en arkiverad utbildning.
    @PatchMapping("/{id}/restore")
    public ProgramResponse restoreProgram(@PathVariable Long id) {
        return programService.restoreProgram(id);
    }
    // Tar bort en utbildning.
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProgram(@PathVariable Long id) {
        programService.deleteProgram(id);
    }
}

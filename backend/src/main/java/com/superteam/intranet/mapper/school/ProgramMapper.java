package com.superteam.intranet.mapper.school;

import com.superteam.intranet.dto.school.ProgramRequest;
import com.superteam.intranet.dto.school.ProgramResponse;
import com.superteam.intranet.model.school.Program;
import com.superteam.intranet.model.school.School;

public class ProgramMapper {

    public static ProgramResponse toResponse(Program program) {
        return new ProgramResponse(
                program.getId(),
                program.getName(),
                program.getSchool().getId(),
                program.getSchool().getName(),
                program.isActive()
        );
    }

    public static Program toEntity(ProgramRequest request, School school) {
        Program program = new Program();

        program.setName(request.name());
        program.setSchool(school);

        return program;
    }
}
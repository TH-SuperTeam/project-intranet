package com.superteam.intranet.dto.school;

import com.superteam.intranet.model.school.SchoolName;

public record ProgramResponse(
        Long id,
        String name,
        Long schoolId,
        SchoolName school,
        boolean isActive
) {
}
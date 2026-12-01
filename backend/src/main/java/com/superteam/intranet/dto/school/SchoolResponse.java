package com.superteam.intranet.dto.school;

import com.superteam.intranet.model.school.SchoolName;

public record SchoolResponse(
        Long id,
        SchoolName name
) {
}
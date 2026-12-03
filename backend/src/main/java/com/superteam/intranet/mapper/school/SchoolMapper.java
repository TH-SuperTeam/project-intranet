package com.superteam.intranet.mapper.school;

import com.superteam.intranet.dto.school.SchoolResponse;
import com.superteam.intranet.model.school.School;

public class SchoolMapper {

    public static SchoolResponse toResponse(School school) {
        return new SchoolResponse(
                school.getId(),
                school.getName()
        );
    }
}
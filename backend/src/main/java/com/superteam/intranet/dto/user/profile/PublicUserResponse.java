package com.superteam.intranet.dto.user.profile;

import com.superteam.intranet.model.school.SchoolName;
import com.superteam.intranet.model.user.UserType;

public record PublicUserResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        String profileImageUrl,
        UserType userType,
        SchoolName school,
        Long programId,
        String programName,
        Long classId,
        String className,
        Boolean classActive
) {
}
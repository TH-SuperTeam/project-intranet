
package com.superteam.intranet.dto.user.profile;

import com.superteam.intranet.model.user.AccessRole;
import com.superteam.intranet.model.school.SchoolName;
import com.superteam.intranet.model.user.UserStatus;
import com.superteam.intranet.model.user.UserType;

import java.time.LocalDateTime;

public record MyProfileResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        String profileImageUrl,
        UserType userType,
        String bio,
        AccessRole accessRole,
        UserStatus status,
        LocalDateTime createdAt,
        SchoolName school,
        Long programId,
        String programName,
        Long classId,
        String className,
        Boolean classActive
) {}


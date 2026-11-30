package com.superteam.intranet.dto.user.shared;

import com.superteam.intranet.model.school.SchoolName;
import com.superteam.intranet.model.user.UserStatus;
import com.superteam.intranet.model.user.UserType;
import com.superteam.intranet.model.user.AccessRole;
import java.time.LocalDateTime;

public record UserResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        UserType userType,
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
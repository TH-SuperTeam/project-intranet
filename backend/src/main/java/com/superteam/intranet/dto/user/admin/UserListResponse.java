
package com.superteam.intranet.dto.user.admin;

import com.superteam.intranet.model.user.AccessRole;
import com.superteam.intranet.model.school.SchoolName;
import com.superteam.intranet.model.user.UserStatus;
import com.superteam.intranet.model.user.UserType;

public record UserListResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        String profileImageUrl,
        UserType userType,
        AccessRole accessRole,
        UserStatus status,
        SchoolName school,
        Boolean programActive,
        Long programId,
        String programName,
        Long classId,
        String className,
        Boolean classActive
) {
}


package com.superteam.intranet.dto.user.profile;

import com.superteam.intranet.model.school.SchoolName;
import com.superteam.intranet.model.user.UserType;
import com.superteam.intranet.model.user.AccessRole;
import com.superteam.intranet.model.user.UserStatus;

public record UserProfileResponse(
        Long id,
        String firstName,
        String lastName,
        String profileImageUrl,
        String email,
        UserType userType,
        AccessRole accessRole,
        UserStatus status,
        String bio,
        SchoolName school,
        Long programId,
        String programName,
        Long classId,
        String className,
        Boolean classActive
) {
}

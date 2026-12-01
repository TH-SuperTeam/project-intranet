package com.superteam.intranet.dto.user.admin;

import com.superteam.intranet.model.user.UserStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateUserStatusRequest(
        @NotNull UserStatus status
) {}

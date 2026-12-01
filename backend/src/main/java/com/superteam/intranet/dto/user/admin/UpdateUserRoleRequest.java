package com.superteam.intranet.dto.user.admin;

import com.superteam.intranet.model.user.AccessRole;
import jakarta.validation.constraints.NotNull;

public record UpdateUserRoleRequest(
        @NotNull AccessRole accessRole
) {}
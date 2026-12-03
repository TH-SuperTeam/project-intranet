package com.superteam.intranet.dto.user.auth;

public record LoginResponse(
        String token,
        String tokenType
) {}

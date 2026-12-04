package com.yurt_yonetim_api.dto;

import com.yurt_yonetim_api.model.Role;

public record AuthResponse(
        String token,
        Long userId,
        String username,
        Role role,
        String displayName
) {}
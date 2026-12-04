package com.yurt_yonetim_api.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "Username, email, or number is required")
        String identifier,

        @NotBlank(message = "Password is required")
        String password
) {}
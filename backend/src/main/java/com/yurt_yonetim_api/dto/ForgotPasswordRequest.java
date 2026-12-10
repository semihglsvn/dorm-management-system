package com.yurt_yonetim_api.dto;

import jakarta.validation.constraints.NotBlank;

public record ForgotPasswordRequest(
        @NotBlank(message = "Email or username is required")
        String identifier
) {}
package com.yurt_yonetim_api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record StudentProfileUpdateRequest(
        @Email(message = "Invalid email format")
        String email,

        @Size(max = 25)
        String phone,

        @Size(max = 255)
        String address
) {}
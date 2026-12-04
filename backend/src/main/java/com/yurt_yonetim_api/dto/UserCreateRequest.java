package com.yurt_yonetim_api.dto;

import com.yurt_yonetim_api.model.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UserCreateRequest(
        @NotNull(message = "Role is required")
        Role role,

        @NotBlank(message = "Username is required")
        @Size(min = 3, max = 50)
        String username,

        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        String email,

        @NotBlank(message = "Password is required")
        @Size(min = 6, max = 100)
        String password,

        @Size(max = 25)
        String phone,

        // Student-specific fields
        @Size(max = 30)
        String studentNumber,

        @Size(max = 60)
        String firstName,

        @Size(max = 60)
        String lastName,

        @Size(max = 255)
        String address,

        // Staff-specific fields
        @Size(max = 30)
        String staffNumber,

        @Size(max = 80)
        String title
) {}
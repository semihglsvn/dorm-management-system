package com.yurt_yonetim_api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record StaffStudentCreateRequest(
        @NotBlank(message = "First name is required")
        @Size(max = 60)
        String firstName,

        @NotBlank(message = "Last name is required")
        @Size(max = 60)
        String lastName,

        @NotBlank(message = "Student number is required")
        @Size(max = 30)
        String studentNumber,

        @NotBlank(message = "Username is required")
        @Size(min = 3, max = 50)
        String username,

        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        @Size(max = 120)
        String email,

        @Size(max = 25)
        String phone,

        @Size(max = 255)
        String address
) {}
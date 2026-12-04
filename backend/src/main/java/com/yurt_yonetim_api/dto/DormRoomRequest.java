package com.yurt_yonetim_api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DormRoomRequest(
        @NotBlank(message = "Building name is required")
        @Size(max = 80)
        String buildingName,

        @NotBlank(message = "Room number is required")
        @Size(max = 20)
        String roomNumber,

        @Min(value = 1, message = "Room capacity must be at least 1")
        int capacity,

        @Size(max = 255)
        String features
) {}
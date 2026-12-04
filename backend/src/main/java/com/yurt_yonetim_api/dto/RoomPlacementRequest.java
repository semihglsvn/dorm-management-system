package com.yurt_yonetim_api.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record RoomPlacementRequest(
        @NotNull(message = "Student ID is required")
        Long studentId,

        @NotNull(message = "Room ID is required")
        Long roomId,

        @NotNull(message = "Start date is required")
        LocalDate startDate,

        @NotNull(message = "End date is required")
        LocalDate endDate
) {}
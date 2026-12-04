package com.yurt_yonetim_api.dto;

import java.time.LocalDate;

public record RoomPlacementResponse(
        Long id,
        Long studentId,
        String studentNumber,
        String studentName,
        Long roomId,
        String buildingName,
        String roomNumber,
        LocalDate startDate,
        LocalDate endDate,
        boolean active
) {}
package com.yurt_yonetim_api.dto;

import java.time.LocalDate;
import java.util.List;

public record StudentResponse(
        Long id,
        String username,
        String email,
        String phone,
        String studentNumber,
        String firstName,
        String lastName,
        String address,
        String currentBuilding,
        String currentRoomNumber,
        Integer currentRoomCapacity,
        LocalDate placementStartDate,
        LocalDate placementEndDate,
        List<RoommateSummaryResponse> roommates
) {}
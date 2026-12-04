package com.yurt_yonetim_api.dto;

public record RoommateSummaryResponse(
        Long studentId,
        String studentNumber,
        String fullName,
        String phone,
        String email
) {}
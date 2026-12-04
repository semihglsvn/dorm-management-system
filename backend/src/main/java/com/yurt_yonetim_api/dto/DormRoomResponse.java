package com.yurt_yonetim_api.dto;

public record DormRoomResponse(
        Long id,
        String buildingName,
        String roomNumber,
        int capacity,
        int activeOccupants,
        int availableSpots,
        String features
) {}
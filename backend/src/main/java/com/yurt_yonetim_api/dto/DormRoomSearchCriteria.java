package com.yurt_yonetim_api.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class DormRoomSearchCriteria {
    private final String buildingName;
    private final String roomNumber;
    private final boolean onlyAvailable;
}
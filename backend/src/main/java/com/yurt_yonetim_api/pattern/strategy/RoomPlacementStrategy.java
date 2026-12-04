package com.yurt_yonetim_api.pattern.strategy;

import com.yurt_yonetim_api.model.DormRoom;
import com.yurt_yonetim_api.model.Student;

import java.time.LocalDate;

public interface RoomPlacementStrategy {
    void validate(DormRoom room, Student student, LocalDate startDate, LocalDate endDate);
}
package com.yurt_yonetim_api.pattern.strategy;

import com.yurt_yonetim_api.exception.BusinessRuleException;
import com.yurt_yonetim_api.exception.OverlappingPlacementException;
import com.yurt_yonetim_api.exception.RoomCapacityExceededException;
import com.yurt_yonetim_api.model.DormRoom;
import com.yurt_yonetim_api.model.Student;
import com.yurt_yonetim_api.repository.RoomPlacementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@RequiredArgsConstructor
public class StandardRoomPlacementStrategy implements RoomPlacementStrategy {

    private final RoomPlacementRepository roomPlacementRepository;

    @Override
    public void validate(DormRoom room, Student student, LocalDate startDate, LocalDate endDate) {
        if (startDate.isAfter(endDate)) {
            throw new BusinessRuleException("Placement start date cannot be after end date.");
        }

        boolean hasStudentConflict = roomPlacementRepository
                .existsOverlappingPlacementForStudent(student.getId(), startDate, endDate);
        if (hasStudentConflict) {
            throw new OverlappingPlacementException(
                    "Student already has an active room placement in the given date range."
            );
        }

        long currentOccupants = roomPlacementRepository
                .countOverlappingPlacementsInRoom(room.getId(), startDate, endDate);
        if (!room.hasAvailableCapacity((int) currentOccupants)) {
            throw new RoomCapacityExceededException(
                    "Room " + room.getBuildingName() + " - " + room.getRoomNumber() + " is at full capacity."
            );
        }
    }
}
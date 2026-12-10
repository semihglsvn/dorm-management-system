package com.yurt_yonetim_api.pattern.strategy;

import com.yurt_yonetim_api.exception.BusinessRuleException;
import com.yurt_yonetim_api.exception.OverlappingPlacementException;
import com.yurt_yonetim_api.exception.RoomCapacityExceededException;
import com.yurt_yonetim_api.model.DormRoom;
import com.yurt_yonetim_api.model.Student;
import com.yurt_yonetim_api.repository.RoomPlacementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Component
@Primary
@RequiredArgsConstructor
public class StandardRoomPlacementStrategy implements RoomPlacementStrategy {

    private static final long MAX_PLACEMENT_DAYS = 366;

    private final RoomPlacementRepository roomPlacementRepository;

    @Override
    public void validate(DormRoom room, Student student, LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            throw new BusinessRuleException("Placement start date and end date are required.");
        }
        if (startDate.isAfter(endDate)) {
            throw new BusinessRuleException("Placement start date cannot be after end date.");
        }

        long durationDays = ChronoUnit.DAYS.between(startDate, endDate) + 1;
        if (durationDays > MAX_PLACEMENT_DAYS) {
            throw new BusinessRuleException(
                    "Placement duration cannot exceed 1 year (" + MAX_PLACEMENT_DAYS + " days). Renew placement for the next term."
            );
        }

        boolean hasStudentConflict = roomPlacementRepository
                .existsOverlappingPlacementForStudent(student.getId(), startDate, endDate);
        if (hasStudentConflict) {
            throw new OverlappingPlacementException(
                    "Student already has an active room placement in the given date range."
            );
        }

        long activeCount = roomPlacementRepository.countByRoomIdAndActiveTrue(room.getId());
        long overlappingCount = roomPlacementRepository
                .countOverlappingPlacementsInRoom(room.getId(), startDate, endDate);
        long effectiveOccupants = Math.max(activeCount, overlappingCount);

        if (effectiveOccupants >= room.getCapacity() || !room.hasAvailableCapacity((int) effectiveOccupants)) {
            throw new RoomCapacityExceededException(
                    "Room " + room.getBuildingName() + " - " + room.getRoomNumber() + " is at full capacity."
            );
        }
    }
}
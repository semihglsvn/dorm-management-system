package com.yurt_yonetim_api.service;

import com.yurt_yonetim_api.dto.DormRoomRequest;
import com.yurt_yonetim_api.dto.DormRoomResponse;
import com.yurt_yonetim_api.dto.DormRoomSearchCriteria;
import com.yurt_yonetim_api.exception.BusinessRuleException;
import com.yurt_yonetim_api.exception.DuplicateResourceException;
import com.yurt_yonetim_api.exception.ResourceNotFoundException;
import com.yurt_yonetim_api.model.DormRoom;
import com.yurt_yonetim_api.repository.DormRoomRepository;
import com.yurt_yonetim_api.repository.RoomPlacementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DormRoomService {

    private final DormRoomRepository dormRoomRepository;
    private final RoomPlacementRepository roomPlacementRepository;

    @Transactional
    public DormRoomResponse createRoom(DormRoomRequest request) {
        String building = request.buildingName().trim();
        String roomNumber = request.roomNumber().trim();

        if (dormRoomRepository.existsByBuildingNameAndRoomNumber(building, roomNumber)) {
            throw new DuplicateResourceException(
                    "Room " + roomNumber + " already exists in building " + building + "."
            );
        }

        DormRoom room = new DormRoom();
        room.setBuildingName(building);
        room.setRoomNumber(roomNumber);
        room.setCapacity(request.capacity());
        room.setFeatures(request.features() != null ? request.features().trim() : null);

        DormRoom saved = dormRoomRepository.save(room);
        return toResponse(saved);
    }

    @Transactional
    public DormRoomResponse updateRoom(Long roomId, DormRoomRequest request) {
        DormRoom room = findRoomById(roomId);
        String building = request.buildingName().trim();
        String roomNumber = request.roomNumber().trim();

        dormRoomRepository.findByBuildingNameAndRoomNumber(building, roomNumber)
                .filter(existing -> !existing.getId().equals(roomId))
                .ifPresent(existing -> {
                    throw new DuplicateResourceException(
                            "Another room with number " + roomNumber + " exists in " + building + "."
                    );
                });

        int activeOccupants = roomPlacementRepository.findByRoomIdAndActiveTrue(roomId).size();
        if (request.capacity() < activeOccupants) {
            throw new BusinessRuleException(
                    "Cannot reduce room capacity below current active occupants (" + activeOccupants + ")."
            );
        }

        room.setBuildingName(building);
        room.setRoomNumber(roomNumber);
        room.setCapacity(request.capacity());
        room.setFeatures(request.features() != null ? request.features().trim() : null);

        return toResponse(dormRoomRepository.save(room));
    }

    @Transactional(readOnly = true)
    public DormRoomResponse getRoomById(Long roomId) {
        return toResponse(findRoomById(roomId));
    }

    @Transactional(readOnly = true)
    public List<DormRoomResponse> searchRooms(DormRoomSearchCriteria criteria) {
        List<DormRoom> rooms = dormRoomRepository.searchRooms(
                criteria.getRoomNumber(),
                criteria.getBuildingName()
        );

        return rooms.stream()
                .map(this::toResponse)
                .filter(roomDto -> !criteria.isOnlyAvailable() || roomDto.availableSpots() > 0)
                .toList();
    }

    @Transactional
    public void deleteRoom(Long roomId) {
        DormRoom room = findRoomById(roomId);
        int activeOccupants = roomPlacementRepository.findByRoomIdAndActiveTrue(roomId).size();
        if (activeOccupants > 0) {
            throw new BusinessRuleException("Cannot delete a room that currently has active students.");
        }
        dormRoomRepository.delete(room);
    }

    public DormRoom findRoomById(Long roomId) {
        return dormRoomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Dorm room not found with id: " + roomId));
    }

    private DormRoomResponse toResponse(DormRoom room) {
        int activeOccupants = roomPlacementRepository.findByRoomIdAndActiveTrue(room.getId()).size();
        int availableSpots = Math.max(0, room.getCapacity() - activeOccupants);
        return new DormRoomResponse(
                room.getId(),
                room.getBuildingName(),
                room.getRoomNumber(),
                room.getCapacity(),
                activeOccupants,
                availableSpots,
                room.getFeatures()
        );
    }
}
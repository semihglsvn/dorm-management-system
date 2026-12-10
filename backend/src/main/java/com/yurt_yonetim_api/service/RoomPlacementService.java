package com.yurt_yonetim_api.service;

import com.yurt_yonetim_api.dto.RoomPlacementRequest;
import com.yurt_yonetim_api.dto.RoomPlacementResponse;
import com.yurt_yonetim_api.exception.BusinessRuleException;
import com.yurt_yonetim_api.exception.ResourceNotFoundException;
import com.yurt_yonetim_api.model.DormRoom;
import com.yurt_yonetim_api.model.RoomPlacement;
import com.yurt_yonetim_api.model.Student;
import com.yurt_yonetim_api.pattern.strategy.RoomPlacementStrategy;
import com.yurt_yonetim_api.repository.RoomPlacementRepository;
import com.yurt_yonetim_api.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RoomPlacementService {

    private final RoomPlacementRepository roomPlacementRepository;
    private final StudentRepository studentRepository;
    private final DormRoomService dormRoomService;
    private final RoomPlacementStrategy placementStrategy;

    @Transactional
    public RoomPlacementResponse assignStudentToRoom(RoomPlacementRequest request) {
        Student student = findStudentById(request.studentId());
        DormRoom room = dormRoomService.findRoomById(request.roomId());

        placementStrategy.validate(room, student, request.startDate(), request.endDate());

        RoomPlacement placement = new RoomPlacement();
        placement.setStudent(student);
        placement.setRoom(room);
        placement.setStartDate(request.startDate());
        placement.setEndDate(request.endDate());
        placement.setActive(true);

        return toResponse(roomPlacementRepository.saveAndFlush(placement));
    }

    @Transactional
    public RoomPlacementResponse transferStudentRoom(RoomPlacementRequest request) {
        Student student = findStudentById(request.studentId());
        DormRoom targetRoom = dormRoomService.findRoomById(request.roomId());

        roomPlacementRepository.findFirstByStudentIdAndActiveTrue(student.getId())
                .ifPresent(current -> {
                    if (current.getRoom().getId().equals(targetRoom.getId())) {
                        throw new BusinessRuleException("Student is already placed in this room.");
                    }
                    current.setActive(false);
                    if (current.getEndDate().isAfter(request.startDate())) {
                        current.setEndDate(request.startDate());
                    }
                    roomPlacementRepository.saveAndFlush(current);
                });

        placementStrategy.validate(targetRoom, student, request.startDate(), request.endDate());

        RoomPlacement nextPlacement = new RoomPlacement();
        nextPlacement.setStudent(student);
        nextPlacement.setRoom(targetRoom);
        nextPlacement.setStartDate(request.startDate());
        nextPlacement.setEndDate(request.endDate());
        nextPlacement.setActive(true);

        return toResponse(roomPlacementRepository.saveAndFlush(nextPlacement));
    }

    @Transactional
    public RoomPlacementResponse deactivatePlacement(Long placementId) {
        RoomPlacement placement = roomPlacementRepository.findById(placementId)
                .orElseThrow(() -> new ResourceNotFoundException("Placement not found with id: " + placementId));

        if (!placement.isActive()) {
            throw new BusinessRuleException("Placement is already inactive.");
        }

        placement.setActive(false);
        if (placement.getEndDate().isAfter(LocalDate.now())) {
            placement.setEndDate(LocalDate.now());
        }

        return toResponse(roomPlacementRepository.saveAndFlush(placement));
    }

    @Transactional(readOnly = true)
    public List<RoomPlacementResponse> getPlacementsByStudent(Long studentId) {
        findStudentById(studentId);
        return roomPlacementRepository.findByStudentIdOrderByStartDateDesc(studentId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<RoomPlacementResponse> getActivePlacementsByRoom(Long roomId) {
        dormRoomService.findRoomById(roomId);
        return roomPlacementRepository.findByRoomIdAndActiveTrue(roomId).stream()
                .map(this::toResponse)
                .toList();
    }

    private Student findStudentById(Long studentId) {
        return studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + studentId));
    }

    private RoomPlacementResponse toResponse(RoomPlacement placement) {
        Student student = placement.getStudent();
        DormRoom room = placement.getRoom();
        return new RoomPlacementResponse(
                placement.getId(),
                student.getId(),
                student.getStudentNumber(),
                student.getDisplayName(),
                room.getId(),
                room.getBuildingName(),
                room.getRoomNumber(),
                placement.getStartDate(),
                placement.getEndDate(),
                placement.isActive()
        );
    }
}
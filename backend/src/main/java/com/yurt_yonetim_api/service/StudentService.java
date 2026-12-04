package com.yurt_yonetim_api.service;

import com.yurt_yonetim_api.dto.RoommateSummaryResponse;
import com.yurt_yonetim_api.dto.StudentProfileUpdateRequest;
import com.yurt_yonetim_api.dto.StudentResponse;
import com.yurt_yonetim_api.exception.DuplicateResourceException;
import com.yurt_yonetim_api.exception.ResourceNotFoundException;
import com.yurt_yonetim_api.exception.UnauthorizedAccessException;
import com.yurt_yonetim_api.model.BaseUser;
import com.yurt_yonetim_api.model.DormRoom;
import com.yurt_yonetim_api.model.Role;
import com.yurt_yonetim_api.model.RoomPlacement;
import com.yurt_yonetim_api.model.Student;
import com.yurt_yonetim_api.repository.BaseUserRepository;
import com.yurt_yonetim_api.repository.RoomPlacementRepository;
import com.yurt_yonetim_api.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class StudentService {

    private final StudentRepository studentRepository;
    private final BaseUserRepository baseUserRepository;
    private final RoomPlacementRepository roomPlacementRepository;

    @Transactional(readOnly = true)
    public List<StudentResponse> listOrSearchStudents(String query) {
        return studentRepository.searchStudents(query).stream()
                .map(this::toStudentResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public StudentResponse getStudentProfile(Long targetStudentId, String requesterUsername) {
        BaseUser requester = getUserByUsername(requesterUsername);
        Student student = findStudentById(targetStudentId);

        if (requester.getRole() == Role.STUDENT && !requester.getId().equals(student.getId())) {
            throw new UnauthorizedAccessException("Students can only view their own profile.");
        }

        return toStudentResponse(student);
    }

    @Transactional
    public StudentResponse updateStudentProfile(
            Long targetStudentId,
            StudentProfileUpdateRequest request,
            String requesterUsername
    ) {
        BaseUser requester = getUserByUsername(requesterUsername);
        Student student = findStudentById(targetStudentId);

        if (requester.getRole() == Role.STUDENT && !requester.getId().equals(student.getId())) {
            throw new UnauthorizedAccessException("Students can only update their own profile.");
        }

        if (request.email() != null && !request.email().isBlank()) {
            String normalizedEmail = request.email().trim().toLowerCase();
            if (!normalizedEmail.equalsIgnoreCase(student.getEmail())
                    && baseUserRepository.existsByEmail(normalizedEmail)) {
                throw new DuplicateResourceException("Email is already in use.");
            }
            student.setEmail(normalizedEmail);
        }

        if (request.phone() != null) {
            student.setPhone(request.phone().trim());
        }

        if (request.address() != null) {
            student.setAddress(request.address().trim());
        }

        Student saved = studentRepository.save(student);
        return toStudentResponse(saved);
    }

    private Student findStudentById(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));
    }

    private BaseUser getUserByUsername(String username) {
        return baseUserRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated user not found: " + username));
    }

    private StudentResponse toStudentResponse(Student student) {
        Optional<RoomPlacement> activePlacementOpt =
                roomPlacementRepository.findFirstByStudentIdAndActiveTrue(student.getId());

        if (activePlacementOpt.isEmpty()) {
            return new StudentResponse(
                    student.getId(),
                    student.getUsername(),
                    student.getEmail(),
                    student.getPhone(),
                    student.getStudentNumber(),
                    student.getFirstName(),
                    student.getLastName(),
                    student.getAddress(),
                    null,
                    null,
                    null,
                    null,
                    null,
                    List.of()
            );
        }

        RoomPlacement activePlacement = activePlacementOpt.get();
        DormRoom room = activePlacement.getRoom();

        List<RoommateSummaryResponse> roommates = roomPlacementRepository
                .findByRoomIdAndActiveTrue(room.getId())
                .stream()
                .map(RoomPlacement::getStudent)
                .filter(other -> !other.getId().equals(student.getId()))
                .map(mate -> new RoommateSummaryResponse(
                        mate.getId(),
                        mate.getStudentNumber(),
                        mate.getDisplayName(),
                        mate.getPhone(),
                        mate.getEmail()
                ))
                .toList();

        return new StudentResponse(
                student.getId(),
                student.getUsername(),
                student.getEmail(),
                student.getPhone(),
                student.getStudentNumber(),
                student.getFirstName(),
                student.getLastName(),
                student.getAddress(),
                room.getBuildingName(),
                room.getRoomNumber(),
                room.getCapacity(),
                activePlacement.getStartDate(),
                activePlacement.getEndDate(),
                roommates
        );
    }
}
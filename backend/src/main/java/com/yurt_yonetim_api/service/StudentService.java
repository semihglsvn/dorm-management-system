package com.yurt_yonetim_api.service;

import com.yurt_yonetim_api.dto.RoommateSummaryResponse;
import com.yurt_yonetim_api.dto.StaffStudentCreateRequest;
import com.yurt_yonetim_api.dto.StudentCreatedResponse;
import com.yurt_yonetim_api.dto.StudentProfileUpdateRequest;
import com.yurt_yonetim_api.dto.StudentResponse;
import com.yurt_yonetim_api.dto.UserCreateRequest;
import com.yurt_yonetim_api.exception.DuplicateResourceException;
import com.yurt_yonetim_api.exception.ResourceNotFoundException;
import com.yurt_yonetim_api.exception.UnauthorizedAccessException;
import com.yurt_yonetim_api.model.BaseUser;
import com.yurt_yonetim_api.model.DormRoom;
import com.yurt_yonetim_api.model.Role;
import com.yurt_yonetim_api.model.RoomPlacement;
import com.yurt_yonetim_api.model.Student;
import com.yurt_yonetim_api.pattern.factory.UserFactoryProvider;
import com.yurt_yonetim_api.repository.BaseUserRepository;
import com.yurt_yonetim_api.repository.RoomPlacementRepository;
import com.yurt_yonetim_api.repository.StudentRepository;
import java.security.SecureRandom;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class StudentService {

    private static final String PASSWORD_CHARS =
            "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789!@#";
    private static final int TEMP_PASSWORD_LENGTH = 10;

    private final StudentRepository studentRepository;
    private final BaseUserRepository baseUserRepository;
    private final RoomPlacementRepository roomPlacementRepository;
    private final UserFactoryProvider userFactoryProvider;
    private final PasswordEncoder passwordEncoder;
    private final MailNotificationService mailNotificationService;

    @Transactional
    public StudentCreatedResponse createStudentByStaff(StaffStudentCreateRequest request) {
        String normalizedUsername = request.username().trim();
        String normalizedEmail = request.email().trim().toLowerCase();
        String normalizedStudentNumber = request.studentNumber().trim();

        if (baseUserRepository.existsByUsername(normalizedUsername)) {
            throw new DuplicateResourceException("Username is already taken.");
        }
        if (baseUserRepository.existsByEmail(normalizedEmail)) {
            throw new DuplicateResourceException("Email is already registered.");
        }
        if (studentRepository.existsByStudentNumber(normalizedStudentNumber)) {
            throw new DuplicateResourceException("Student number is already registered.");
        }

        String rawPassword = generateTemporaryPassword();
        String encodedPassword = passwordEncoder.encode(rawPassword);

        UserCreateRequest factoryPayload = new UserCreateRequest(
                Role.STUDENT,
                normalizedUsername,
                normalizedEmail,
                rawPassword,
                request.phone(),
                normalizedStudentNumber,
                request.firstName(),
                request.lastName(),
                request.address(),
                null,
                null
        );

        BaseUser created = userFactoryProvider
                .getFactory(Role.STUDENT)
                .createUser(factoryPayload, encodedPassword);

        Student savedStudent = studentRepository.save((Student) created);

        boolean emailSent = mailNotificationService.sendStudentAccountCredentials(
                savedStudent.getEmail(),
                savedStudent.getDisplayName(),
                savedStudent.getUsername(),
                savedStudent.getStudentNumber(),
                rawPassword
        );

        return new StudentCreatedResponse(toStudentResponse(savedStudent), emailSent);
    }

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

    private String generateTemporaryPassword() {
        SecureRandom random = new SecureRandom();
        StringBuilder sb = new StringBuilder(TEMP_PASSWORD_LENGTH);
        for (int i = 0; i < TEMP_PASSWORD_LENGTH; i++) {
            sb.append(PASSWORD_CHARS.charAt(random.nextInt(PASSWORD_CHARS.length())));
        }
        return sb.toString();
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
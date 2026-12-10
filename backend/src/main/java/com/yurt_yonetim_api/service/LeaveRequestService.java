package com.yurt_yonetim_api.service;

import com.yurt_yonetim_api.dto.LeaveRequestCreateDto;
import com.yurt_yonetim_api.dto.LeaveRequestResponse;
import com.yurt_yonetim_api.dto.LeaveReviewRequest;
import com.yurt_yonetim_api.exception.InvalidLeaveDateException;
import com.yurt_yonetim_api.exception.ResourceNotFoundException;
import com.yurt_yonetim_api.exception.UnauthorizedAccessException;
import com.yurt_yonetim_api.model.BaseUser;
import com.yurt_yonetim_api.model.DormRoom;
import com.yurt_yonetim_api.model.LeaveRequest;
import com.yurt_yonetim_api.model.LeaveStatus;
import com.yurt_yonetim_api.model.Role;
import com.yurt_yonetim_api.model.RoomPlacement;
import com.yurt_yonetim_api.model.Student;
import com.yurt_yonetim_api.pattern.observer.LeaveRequestEventPublisher;
import com.yurt_yonetim_api.pattern.singleton.DormitoryPolicyManager;
import com.yurt_yonetim_api.pattern.state.LeaveRequestState;
import com.yurt_yonetim_api.pattern.state.LeaveStateResolver;
import com.yurt_yonetim_api.repository.BaseUserRepository;
import com.yurt_yonetim_api.repository.LeaveRequestRepository;
import com.yurt_yonetim_api.repository.RoomPlacementRepository;
import com.yurt_yonetim_api.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class LeaveRequestService {

    private final LeaveRequestRepository leaveRequestRepository;
    private final StudentRepository studentRepository;
    private final BaseUserRepository baseUserRepository;
    private final RoomPlacementRepository roomPlacementRepository;
    private final LeaveStateResolver leaveStateResolver;
    private final LeaveRequestEventPublisher eventPublisher;

    @Transactional
    public LeaveRequestResponse createLeaveRequest(LeaveRequestCreateDto dto, String requesterUsername) {
        BaseUser requester = getUserByUsername(requesterUsername);
        Student student = findStudentByUserId(requester.getId());

        DormitoryPolicyManager policy = DormitoryPolicyManager.getInstance();
        validateLeaveDates(dto.startDate(), dto.endDate(), policy);

        LeaveRequest leaveRequest = new LeaveRequest();
        leaveRequest.setStudent(student);
        leaveRequest.setStartDate(dto.startDate());
        leaveRequest.setEndDate(dto.endDate());
        leaveRequest.setReason(dto.reason().trim());
        leaveRequest.setStatus(LeaveStatus.PENDING);

        LeaveRequest saved = leaveRequestRepository.save(leaveRequest);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<LeaveRequestResponse> getAllLeaveRequestsForStaff(String requesterUsername) {
        BaseUser requester = getUserByUsername(requesterUsername);
        if (requester.getRole() != Role.STAFF) {
            throw new UnauthorizedAccessException("Only staff can view all leave requests.");
        }

        return leaveRequestRepository.findAllByOrderByStartDateDesc().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<LeaveRequestResponse> getMyLeaveRequests(String requesterUsername) {
        BaseUser requester = getUserByUsername(requesterUsername);
        Student student = findStudentByUserId(requester.getId());

        return leaveRequestRepository.findByStudentIdOrderByStartDateDesc(student.getId()).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<LeaveRequestResponse> getStudentLeaveHistoryForStaff(Long studentId, String requesterUsername) {
        BaseUser requester = getUserByUsername(requesterUsername);
        if (requester.getRole() != Role.STAFF) {
            throw new UnauthorizedAccessException("Only staff can inspect another student's leave history.");
        }

        studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + studentId));

        return leaveRequestRepository.findByStudentIdOrderByStartDateDesc(studentId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<LeaveRequestResponse> getPendingLeaveRequests() {
        return leaveRequestRepository.findByStatusOrderByCreatedAtAsc(LeaveStatus.PENDING).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<LeaveRequestResponse> getStudentsOnLeaveInRange(LocalDate startDate, LocalDate endDate) {
        if (startDate.isAfter(endDate)) {
            throw new InvalidLeaveDateException("Start date cannot be after end date.");
        }
        return leaveRequestRepository.findApprovedLeavesInRange(startDate, endDate).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public LeaveRequestResponse approveLeave(Long leaveId, LeaveReviewRequest reviewRequest) {
        LeaveRequest leaveRequest = findLeaveById(leaveId);
        LeaveRequestState state = leaveStateResolver.resolve(leaveRequest.getStatus());
        state.approve(leaveRequest, reviewRequest != null ? reviewRequest.comment() : null);

        LeaveRequest saved = leaveRequestRepository.save(leaveRequest);
        eventPublisher.notifyDecision(saved);
        return toResponse(saved);
    }

    @Transactional
    public LeaveRequestResponse rejectLeave(Long leaveId, LeaveReviewRequest reviewRequest) {
        LeaveRequest leaveRequest = findLeaveById(leaveId);
        LeaveRequestState state = leaveStateResolver.resolve(leaveRequest.getStatus());
        state.reject(leaveRequest, reviewRequest != null ? reviewRequest.comment() : null);

        LeaveRequest saved = leaveRequestRepository.save(leaveRequest);
        eventPublisher.notifyDecision(saved);
        return toResponse(saved);
    }

    private void validateLeaveDates(LocalDate startDate, LocalDate endDate, DormitoryPolicyManager policy) {
        if (startDate.isAfter(endDate)) {
            throw new InvalidLeaveDateException("Leave start date cannot be after end date.");
        }
        if (!policy.isAllowPastStartDate() && startDate.isBefore(LocalDate.now())) {
            throw new InvalidLeaveDateException("Leave start date cannot be in the past.");
        }
        long requestedDays = policy.calculateLeaveDays(startDate, endDate);
        if (requestedDays > policy.getMaxLeaveDays()) {
            throw new InvalidLeaveDateException(
                    "Leave duration (" + requestedDays + " days) exceeds maximum allowed ("
                            + policy.getMaxLeaveDays() + " days)."
            );
        }
    }

    private LeaveRequest findLeaveById(Long leaveId) {
        return leaveRequestRepository.findById(leaveId)
                .orElseThrow(() -> new ResourceNotFoundException("Leave request not found with id: " + leaveId));
    }

    private Student findStudentByUserId(Long userId) {
        return studentRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found for user id: " + userId));
    }

    private BaseUser getUserByUsername(String username) {
        return baseUserRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated user not found: " + username));
    }

    private LeaveRequestResponse toResponse(LeaveRequest leave) {
        Student student = leave.getStudent();
        Optional<RoomPlacement> activePlacement =
                roomPlacementRepository.findFirstByStudentIdAndActiveTrue(student.getId());
        String roomNumber = activePlacement
                .map(RoomPlacement::getRoom)
                .map(DormRoom::getRoomNumber)
                .orElse(null);

        return new LeaveRequestResponse(
                leave.getId(),
                student.getId(),
                student.getStudentNumber(),
                student.getDisplayName(),
                roomNumber,
                leave.getStartDate(),
                leave.getEndDate(),
                leave.getReason(),
                leave.getStaffComment(),
                leave.getStatus(),
                leave.getCreatedAt()
        );
    }
}
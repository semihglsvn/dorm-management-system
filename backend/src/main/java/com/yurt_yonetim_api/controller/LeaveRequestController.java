package com.yurt_yonetim_api.controller;

import com.yurt_yonetim_api.controller.doc.LeaveRequestControllerDoc;
import com.yurt_yonetim_api.dto.LeaveRequestCreateDto;
import com.yurt_yonetim_api.dto.LeaveRequestResponse;
import com.yurt_yonetim_api.dto.LeaveReviewRequest;
import com.yurt_yonetim_api.service.LeaveRequestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/leaves")
@RequiredArgsConstructor
public class LeaveRequestController implements LeaveRequestControllerDoc {

    private final LeaveRequestService leaveRequestService;

    @Override
    @PostMapping
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<LeaveRequestResponse> create(
            @Valid @RequestBody LeaveRequestCreateDto dto,
            Authentication authentication
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(leaveRequestService.createLeaveRequest(dto, authentication.getName()));
    }

    @Override
    @GetMapping
    @PreAuthorize("hasRole('STAFF')")
    public ResponseEntity<List<LeaveRequestResponse>> allLeaves(Authentication authentication) {
        return ResponseEntity.ok(leaveRequestService.getAllLeaveRequestsForStaff(authentication.getName()));
    }

    @Override
    @GetMapping("/me")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<List<LeaveRequestResponse>> myLeaves(Authentication authentication) {
        return ResponseEntity.ok(leaveRequestService.getMyLeaveRequests(authentication.getName()));
    }

    @Override
    @GetMapping("/pending")
    @PreAuthorize("hasRole('STAFF')")
    public ResponseEntity<List<LeaveRequestResponse>> pending() {
        return ResponseEntity.ok(leaveRequestService.getPendingLeaveRequests());
    }

    @Override
    @GetMapping("/on-leave")
    @PreAuthorize("hasRole('STAFF')")
    public ResponseEntity<List<LeaveRequestResponse>> onLeaveInRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        return ResponseEntity.ok(leaveRequestService.getStudentsOnLeaveInRange(startDate, endDate));
    }

    @Override
    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasRole('STAFF')")
    public ResponseEntity<List<LeaveRequestResponse>> byStudent(
            @PathVariable Long studentId,
            Authentication authentication
    ) {
        return ResponseEntity.ok(
                leaveRequestService.getStudentLeaveHistoryForStaff(studentId, authentication.getName())
        );
    }

    @Override
    @PatchMapping("/{leaveId}/approve")
    @PreAuthorize("hasRole('STAFF')")
    public ResponseEntity<LeaveRequestResponse> approve(
            @PathVariable Long leaveId,
            @RequestBody(required = false) LeaveReviewRequest reviewRequest
    ) {
        return ResponseEntity.ok(leaveRequestService.approveLeave(leaveId, reviewRequest));
    }

    @Override
    @PatchMapping("/{leaveId}/reject")
    @PreAuthorize("hasRole('STAFF')")
    public ResponseEntity<LeaveRequestResponse> reject(
            @PathVariable Long leaveId,
            @RequestBody(required = false) LeaveReviewRequest reviewRequest
    ) {
        return ResponseEntity.ok(leaveRequestService.rejectLeave(leaveId, reviewRequest));
    }
}
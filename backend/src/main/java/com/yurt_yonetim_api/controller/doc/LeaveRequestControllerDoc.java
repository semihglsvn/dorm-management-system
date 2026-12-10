package com.yurt_yonetim_api.controller.doc;

import com.yurt_yonetim_api.dto.LeaveRequestCreateDto;
import com.yurt_yonetim_api.dto.LeaveRequestResponse;
import com.yurt_yonetim_api.dto.LeaveReviewRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.List;

@Tag(name = "Leave Requests", description = "Student leave requests, staff review workflow, and leave queries")
public interface LeaveRequestControllerDoc {

    @Operation(
            summary = "Create leave request (Student)",
            description = "Submits a new leave request with start date, end date, and reason."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Leave request submitted"),
            @ApiResponse(responseCode = "400", description = "Invalid dates or policy rule violation"),
            @ApiResponse(responseCode = "403", description = "Student role required")
    })
    ResponseEntity<LeaveRequestResponse> create(
            @Valid @RequestBody LeaveRequestCreateDto dto,
            @Parameter(hidden = true) Authentication authentication
    );

    @Operation(
            summary = "Get all leave requests (Staff)",
            description = "Returns all student leave requests ordered by start date descending."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "All leave requests retrieved"),
            @ApiResponse(responseCode = "403", description = "Staff role required")
    })
    ResponseEntity<List<LeaveRequestResponse>> allLeaves(
            @Parameter(hidden = true) Authentication authentication
    );

    @Operation(
            summary = "Get my leave requests (Student)",
            description = "Returns the authenticated student's leave requests and history."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Student leave requests retrieved"),
            @ApiResponse(responseCode = "403", description = "Student role required")
    })
    ResponseEntity<List<LeaveRequestResponse>> myLeaves(
            @Parameter(hidden = true) Authentication authentication
    );

    @Operation(
            summary = "Get pending leave requests (Staff)",
            description = "Returns leave requests awaiting staff approval or rejection."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pending leave requests retrieved"),
            @ApiResponse(responseCode = "403", description = "Staff role required")
    })
    ResponseEntity<List<LeaveRequestResponse>> pending();

    @Operation(
            summary = "Get approved leaves in date range (Staff)",
            description = "Lists students with approved leave overlapping the given start and end dates."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Approved leaves in range retrieved"),
            @ApiResponse(responseCode = "400", description = "Start date after end date"),
            @ApiResponse(responseCode = "403", description = "Staff role required")
    })
    ResponseEntity<List<LeaveRequestResponse>> onLeaveInRange(
            @Parameter(description = "Range start date (YYYY-MM-DD)")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "Range end date (YYYY-MM-DD)")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    );

    @Operation(
            summary = "Get leave history for a student (Staff)",
            description = "Returns leave history for the specified student ID."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Student leave history retrieved"),
            @ApiResponse(responseCode = "403", description = "Staff role required"),
            @ApiResponse(responseCode = "404", description = "Student not found")
    })
    ResponseEntity<List<LeaveRequestResponse>> byStudent(
            @PathVariable Long studentId,
            @Parameter(hidden = true) Authentication authentication
    );

    @Operation(
            summary = "Approve leave request (Staff)",
            description = "Approves a pending leave request with an optional staff comment."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Leave request approved"),
            @ApiResponse(responseCode = "400", description = "Invalid state transition"),
            @ApiResponse(responseCode = "403", description = "Staff role required"),
            @ApiResponse(responseCode = "404", description = "Leave request not found")
    })
    ResponseEntity<LeaveRequestResponse> approve(
            @PathVariable Long leaveId,
            @RequestBody(required = false) LeaveReviewRequest reviewRequest
    );

    @Operation(
            summary = "Reject leave request (Staff)",
            description = "Rejects a pending leave request with an optional staff comment."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Leave request rejected"),
            @ApiResponse(responseCode = "400", description = "Invalid state transition"),
            @ApiResponse(responseCode = "403", description = "Staff role required"),
            @ApiResponse(responseCode = "404", description = "Leave request not found")
    })
    ResponseEntity<LeaveRequestResponse> reject(
            @PathVariable Long leaveId,
            @RequestBody(required = false) LeaveReviewRequest reviewRequest
    );
}
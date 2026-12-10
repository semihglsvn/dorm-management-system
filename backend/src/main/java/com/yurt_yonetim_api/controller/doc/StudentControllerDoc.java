package com.yurt_yonetim_api.controller.doc;

import com.yurt_yonetim_api.dto.StaffStudentCreateRequest;
import com.yurt_yonetim_api.dto.StudentCreatedResponse;
import com.yurt_yonetim_api.dto.StudentProfileUpdateRequest;
import com.yurt_yonetim_api.dto.StudentResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Tag(name = "Students", description = "Student account management, search, and profile endpoints")
public interface StudentControllerDoc {

    @Operation(
            summary = "Create student account (Staff)",
            description = "Creates a new student account, generates temporary credentials, and dispatches credentials via email."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Student created"),
            @ApiResponse(responseCode = "400", description = "Invalid request payload"),
            @ApiResponse(responseCode = "403", description = "Staff role required"),
            @ApiResponse(responseCode = "409", description = "Duplicate username, email, or student number")
    })
    ResponseEntity<StudentCreatedResponse> createStudent(
            @Valid @RequestBody StaffStudentCreateRequest request
    );

    @Operation(
            summary = "List or search students (Staff)",
            description = "Returns all students or filters by name, surname, student number, or room number."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Students retrieved"),
            @ApiResponse(responseCode = "403", description = "Staff role required")
    })
    ResponseEntity<List<StudentResponse>> listOrSearch(
            @Parameter(description = "Optional search filter (name, surname, student number, or room number)")
            @RequestParam(required = false) String query
    );

    @Operation(
            summary = "Get student profile",
            description = "Returns student profile, active room info, and roommates. Students can only access their own profile."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Student profile retrieved"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Student not found")
    })
    ResponseEntity<StudentResponse> getById(
            @PathVariable Long studentId,
            @Parameter(hidden = true) Authentication authentication
    );

    @Operation(
            summary = "Update student profile",
            description = "Updates allowed profile fields (email, phone, address). Students can only update their own profile."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Profile updated"),
            @ApiResponse(responseCode = "400", description = "Invalid profile fields"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Student not found"),
            @ApiResponse(responseCode = "409", description = "Email already in use")
    })
    ResponseEntity<StudentResponse> updateProfile(
            @PathVariable Long studentId,
            @Valid @RequestBody StudentProfileUpdateRequest request,
            @Parameter(hidden = true) Authentication authentication
    );
}
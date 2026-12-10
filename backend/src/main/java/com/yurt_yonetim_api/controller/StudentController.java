package com.yurt_yonetim_api.controller;

import com.yurt_yonetim_api.controller.doc.StudentControllerDoc;
import com.yurt_yonetim_api.dto.StaffStudentCreateRequest;
import com.yurt_yonetim_api.dto.StudentCreatedResponse;
import com.yurt_yonetim_api.dto.StudentProfileUpdateRequest;
import com.yurt_yonetim_api.dto.StudentResponse;
import com.yurt_yonetim_api.service.StudentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
public class StudentController implements StudentControllerDoc {

    private final StudentService studentService;

    @Override
    @PostMapping
    @PreAuthorize("hasRole('STAFF')")
    public ResponseEntity<StudentCreatedResponse> createStudent(
            @Valid @RequestBody StaffStudentCreateRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(studentService.createStudentByStaff(request));
    }

    @Override
    @GetMapping
    @PreAuthorize("hasRole('STAFF')")
    public ResponseEntity<List<StudentResponse>> listOrSearch(
            @RequestParam(required = false) String query
    ) {
        return ResponseEntity.ok(studentService.listOrSearchStudents(query));
    }

    @Override
    @GetMapping("/{studentId}")
    @PreAuthorize("hasAnyRole('STUDENT', 'STAFF')")
    public ResponseEntity<StudentResponse> getById(
            @PathVariable Long studentId,
            Authentication authentication
    ) {
        return ResponseEntity.ok(studentService.getStudentProfile(studentId, authentication.getName()));
    }

    @Override
    @PutMapping("/{studentId}/profile")
    @PreAuthorize("hasAnyRole('STUDENT', 'STAFF')")
    public ResponseEntity<StudentResponse> updateProfile(
            @PathVariable Long studentId,
            @Valid @RequestBody StudentProfileUpdateRequest request,
            Authentication authentication
    ) {
        return ResponseEntity.ok(
                studentService.updateStudentProfile(studentId, request, authentication.getName())
        );
    }
}
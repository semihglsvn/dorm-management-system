package com.yurt_yonetim_api.controller;

import com.yurt_yonetim_api.controller.doc.RoomPlacementControllerDoc;
import com.yurt_yonetim_api.dto.RoomPlacementRequest;
import com.yurt_yonetim_api.dto.RoomPlacementResponse;
import com.yurt_yonetim_api.service.RoomPlacementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/placements")
@RequiredArgsConstructor
public class RoomPlacementController implements RoomPlacementControllerDoc {

    private final RoomPlacementService roomPlacementService;

    @Override
    @PostMapping
    @PreAuthorize("hasRole('STAFF')")
    public ResponseEntity<RoomPlacementResponse> assign(@Valid @RequestBody RoomPlacementRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(roomPlacementService.assignStudentToRoom(request));
    }

    @Override
    @PostMapping("/transfer")
    @PreAuthorize("hasRole('STAFF')")
    public ResponseEntity<RoomPlacementResponse> transfer(@Valid @RequestBody RoomPlacementRequest request) {
        return ResponseEntity.ok(roomPlacementService.transferStudentRoom(request));
    }

    @Override
    @PatchMapping("/{placementId}/deactivate")
    @PreAuthorize("hasRole('STAFF')")
    public ResponseEntity<RoomPlacementResponse> deactivate(@PathVariable Long placementId) {
        return ResponseEntity.ok(roomPlacementService.deactivatePlacement(placementId));
    }

    @Override
    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasRole('STAFF')")
    public ResponseEntity<List<RoomPlacementResponse>> byStudent(@PathVariable Long studentId) {
        return ResponseEntity.ok(roomPlacementService.getPlacementsByStudent(studentId));
    }

    @Override
    @GetMapping("/room/{roomId}/active")
    @PreAuthorize("hasRole('STAFF')")
    public ResponseEntity<List<RoomPlacementResponse>> activeByRoom(@PathVariable Long roomId) {
        return ResponseEntity.ok(roomPlacementService.getActivePlacementsByRoom(roomId));
    }
}
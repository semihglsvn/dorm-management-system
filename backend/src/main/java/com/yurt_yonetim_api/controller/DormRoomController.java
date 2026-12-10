package com.yurt_yonetim_api.controller;

import com.yurt_yonetim_api.controller.doc.DormRoomControllerDoc;
import com.yurt_yonetim_api.dto.DormRoomRequest;
import com.yurt_yonetim_api.dto.DormRoomResponse;
import com.yurt_yonetim_api.dto.DormRoomSearchCriteria;
import com.yurt_yonetim_api.service.DormRoomService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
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
@RequestMapping("/api/rooms")
@RequiredArgsConstructor
public class DormRoomController implements DormRoomControllerDoc {

    private final DormRoomService dormRoomService;

    @Override
    @PostMapping
    @PreAuthorize("hasRole('STAFF')")
    public ResponseEntity<DormRoomResponse> create(@Valid @RequestBody DormRoomRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(dormRoomService.createRoom(request));
    }

    @Override
    @PutMapping("/{roomId}")
    @PreAuthorize("hasRole('STAFF')")
    public ResponseEntity<DormRoomResponse> update(
            @PathVariable Long roomId,
            @Valid @RequestBody DormRoomRequest request
    ) {
        return ResponseEntity.ok(dormRoomService.updateRoom(roomId, request));
    }

    @Override
    @GetMapping("/{roomId}")
    @PreAuthorize("hasAnyRole('STUDENT', 'STAFF')")
    public ResponseEntity<DormRoomResponse> getById(@PathVariable Long roomId) {
        return ResponseEntity.ok(dormRoomService.getRoomById(roomId));
    }

    @Override
    @GetMapping
    @PreAuthorize("hasAnyRole('STUDENT', 'STAFF')")
    public ResponseEntity<List<DormRoomResponse>> search(
            @RequestParam(required = false) String buildingName,
            @RequestParam(required = false) String roomNumber,
            @RequestParam(defaultValue = "false") boolean onlyAvailable
    ) {
        DormRoomSearchCriteria criteria = DormRoomSearchCriteria.builder()
                .buildingName(buildingName)
                .roomNumber(roomNumber)
                .onlyAvailable(onlyAvailable)
                .build();
        return ResponseEntity.ok(dormRoomService.searchRooms(criteria));
    }

    @Override
    @DeleteMapping("/{roomId}")
    @PreAuthorize("hasRole('STAFF')")
    public ResponseEntity<Void> delete(@PathVariable Long roomId) {
        dormRoomService.deleteRoom(roomId);
        return ResponseEntity.noContent().build();
    }
}
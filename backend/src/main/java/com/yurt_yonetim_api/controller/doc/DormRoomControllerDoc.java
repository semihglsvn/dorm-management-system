package com.yurt_yonetim_api.controller.doc;

import com.yurt_yonetim_api.dto.DormRoomRequest;
import com.yurt_yonetim_api.dto.DormRoomResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Tag(name = "Dorm Rooms", description = "Dormitory room creation, updates, occupancy search, and removal")
public interface DormRoomControllerDoc {

    @Operation(
            summary = "Create dorm room (Staff)",
            description = "Creates a new room with building name, room number, capacity, and optional features."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Room created"),
            @ApiResponse(responseCode = "400", description = "Invalid room payload"),
            @ApiResponse(responseCode = "403", description = "Staff role required"),
            @ApiResponse(responseCode = "409", description = "Room already exists in building")
    })
    ResponseEntity<DormRoomResponse> create(@Valid @RequestBody DormRoomRequest request);

    @Operation(
            summary = "Update dorm room (Staff)",
            description = "Updates room details while ensuring capacity is not reduced below active occupants."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Room updated"),
            @ApiResponse(responseCode = "400", description = "Capacity below active occupants or invalid input"),
            @ApiResponse(responseCode = "403", description = "Staff role required"),
            @ApiResponse(responseCode = "404", description = "Room not found"),
            @ApiResponse(responseCode = "409", description = "Duplicate building and room number")
    })
    ResponseEntity<DormRoomResponse> update(
            @PathVariable Long roomId,
            @Valid @RequestBody DormRoomRequest request
    );

    @Operation(
            summary = "Get room by ID",
            description = "Returns room details and current occupancy counts."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Room retrieved"),
            @ApiResponse(responseCode = "404", description = "Room not found")
    })
    ResponseEntity<DormRoomResponse> getById(@PathVariable Long roomId);

    @Operation(
            summary = "List or search dorm rooms",
            description = "Filters rooms by building name, room number, or availability."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Rooms retrieved")
    })
    ResponseEntity<List<DormRoomResponse>> search(
            @Parameter(description = "Optional building name filter")
            @RequestParam(required = false) String buildingName,
            @Parameter(description = "Optional room number filter")
            @RequestParam(required = false) String roomNumber,
            @Parameter(description = "Return only rooms with available spots")
            @RequestParam(defaultValue = "false") boolean onlyAvailable
    );

    @Operation(
            summary = "Delete dorm room (Staff)",
            description = "Deletes a room only if it has no active placements."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Room deleted"),
            @ApiResponse(responseCode = "400", description = "Room has active placements"),
            @ApiResponse(responseCode = "403", description = "Staff role required"),
            @ApiResponse(responseCode = "404", description = "Room not found")
    })
    ResponseEntity<Void> delete(@PathVariable Long roomId);
}
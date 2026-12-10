package com.yurt_yonetim_api.controller.doc;

import com.yurt_yonetim_api.dto.RoomPlacementRequest;
import com.yurt_yonetim_api.dto.RoomPlacementResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@Tag(name = "Room Placements", description = "Assigning, transferring, deactivating, and querying room placements")
public interface RoomPlacementControllerDoc {

    @Operation(
            summary = "Assign student to room (Staff)",
            description = "Creates an active placement after checking capacity, date range, and student placement overlaps."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Placement created"),
            @ApiResponse(responseCode = "400", description = "Invalid dates or business rule violation"),
            @ApiResponse(responseCode = "403", description = "Staff role required"),
            @ApiResponse(responseCode = "404", description = "Student or room not found"),
            @ApiResponse(responseCode = "409", description = "Room full or overlapping placement")
    })
    ResponseEntity<RoomPlacementResponse> assign(@Valid @RequestBody RoomPlacementRequest request);

    @Operation(
            summary = "Transfer student to another room (Staff)",
            description = "Deactivates the current active placement if present and creates a new placement in the target room."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Room transfer completed"),
            @ApiResponse(responseCode = "400", description = "Invalid request or same room"),
            @ApiResponse(responseCode = "403", description = "Staff role required"),
            @ApiResponse(responseCode = "404", description = "Student or room not found"),
            @ApiResponse(responseCode = "409", description = "Target room full or overlapping placement")
    })
    ResponseEntity<RoomPlacementResponse> transfer(@Valid @RequestBody RoomPlacementRequest request);

    @Operation(
            summary = "Deactivate placement (Staff)",
            description = "Marks an active placement as inactive and updates end date if in the future."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Placement deactivated"),
            @ApiResponse(responseCode = "400", description = "Placement already inactive"),
            @ApiResponse(responseCode = "403", description = "Staff role required"),
            @ApiResponse(responseCode = "404", description = "Placement not found")
    })
    ResponseEntity<RoomPlacementResponse> deactivate(@PathVariable Long placementId);

    @Operation(
            summary = "Get placements by student (Staff)",
            description = "Lists placement history for a given student ordered by start date descending."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Placements retrieved"),
            @ApiResponse(responseCode = "403", description = "Staff role required"),
            @ApiResponse(responseCode = "404", description = "Student not found")
    })
    ResponseEntity<List<RoomPlacementResponse>> byStudent(@PathVariable Long studentId);

    @Operation(
            summary = "Get active placements by room (Staff)",
            description = "Lists currently active placements in a specific room."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Active placements retrieved"),
            @ApiResponse(responseCode = "403", description = "Staff role required"),
            @ApiResponse(responseCode = "404", description = "Room not found")
    })
    ResponseEntity<List<RoomPlacementResponse>> activeByRoom(@PathVariable Long roomId);
}
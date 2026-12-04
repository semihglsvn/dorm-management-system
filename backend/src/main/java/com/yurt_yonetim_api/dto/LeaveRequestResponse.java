package com.yurt_yonetim_api.dto;

import com.yurt_yonetim_api.model.LeaveStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record LeaveRequestResponse(
        Long id,
        Long studentId,
        String studentNumber,
        String studentName,
        String roomNumber,
        LocalDate startDate,
        LocalDate endDate,
        String reason,
        String staffComment,
        LeaveStatus status,
        LocalDateTime createdAt
) {}
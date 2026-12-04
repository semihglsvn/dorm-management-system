package com.yurt_yonetim_api.dto;

import jakarta.validation.constraints.Size;

public record LeaveReviewRequest(
        @Size(max = 500)
        String comment
) {}
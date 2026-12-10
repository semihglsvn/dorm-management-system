package com.yurt_yonetim_api.dto;

public record StudentCreatedResponse(
        StudentResponse student,
        boolean emailSent
) {}
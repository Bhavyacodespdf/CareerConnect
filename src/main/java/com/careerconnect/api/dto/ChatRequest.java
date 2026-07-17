package com.careerconnect.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Contract per section 8.4. studentId/driveId optional (general FAQ works without them). */
public record ChatRequest(
        String studentId,
        String driveId,
        @NotBlank(message = "message must not be blank")
        @Size(max = 2000, message = "message must be at most 2000 characters") String message
) {}

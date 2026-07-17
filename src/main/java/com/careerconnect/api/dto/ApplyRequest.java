package com.careerconnect.api.dto;

import jakarta.validation.constraints.NotBlank;

/** Matches the example contract in section 7.2. */
public record ApplyRequest(@NotBlank(message = "studentId must not be blank") String studentId) {}

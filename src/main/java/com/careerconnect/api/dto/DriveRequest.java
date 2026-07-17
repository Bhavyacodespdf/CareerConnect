package com.careerconnect.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

public record DriveRequest(
        @NotBlank(message = "companyId must not be blank") String companyId,
        @NotBlank(message = "role must not be blank") String role,
        String location,
        @NotNull(message = "packageLpa is required")
        @PositiveOrZero(message = "packageLpa cannot be negative") Double packageLpa,
        @NotNull(message = "deadline is required")
        @Future(message = "deadline must be in the future") LocalDateTime deadline,
        @Valid CriteriaDto criteria
) {}

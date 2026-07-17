package com.careerconnect.api.dto;

import jakarta.validation.constraints.*;
import java.util.Set;

/** Used for both POST (create) and PUT (full update). Email ignored on update. */
public record StudentRequest(
        @NotBlank(message = "name must not be blank") String name,
        @NotBlank(message = "email must not be blank") @Email(message = "email must be valid") String email,
        @NotBlank(message = "programme must not be blank") String programme,
        @NotNull(message = "graduationYear is required")
        @Min(value = 2000, message = "graduationYear must be realistic")
        @Max(value = 2100, message = "graduationYear must be realistic") Integer graduationYear,
        @NotNull(message = "cgpa is required")
        @DecimalMin(value = "0.0", message = "cgpa must be >= 0.0")
        @DecimalMax(value = "10.0", message = "cgpa must be <= 10.0") Double cgpa,
        @NotNull(message = "activeBacklogs is required")
        @Min(value = 0, message = "activeBacklogs cannot be negative") Integer activeBacklogs,
        Set<String> skills
) {}

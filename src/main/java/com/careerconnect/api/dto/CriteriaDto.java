package com.careerconnect.api.dto;

import com.careerconnect.model.EligibilityCriteria;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import java.util.Set;

/** Nested inside DriveRequest. All fields optional = unrestricted dimension. */
public record CriteriaDto(
        @DecimalMin(value = "0.0", message = "minCgpa must be >= 0.0")
        @DecimalMax(value = "10.0", message = "minCgpa must be <= 10.0") Double minCgpa,
        @Min(value = 0, message = "maxActiveBacklogs cannot be negative") Integer maxActiveBacklogs,
        Integer requiredGraduationYear,
        Set<String> allowedProgrammes,
        Set<String> requiredSkills
) {
    public EligibilityCriteria toDomain() {
        return new EligibilityCriteria(minCgpa, maxActiveBacklogs, requiredGraduationYear,
                allowedProgrammes, requiredSkills);
    }
    public static EligibilityCriteria unrestricted() {
        return new EligibilityCriteria(null, null, null, null, null);
    }
}

package com.careerconnect.api.dto;

import com.careerconnect.model.EligibilityResult;
import java.util.List;

/** Matches the example contract in section 7.3. */
public record EligibilityResponse(String studentId, String driveId, boolean eligible, List<String> reasons) {
    public static EligibilityResponse from(String studentId, String driveId, EligibilityResult r) {
        return new EligibilityResponse(studentId, driveId, r.isEligible(), r.getReasons());
    }
}

package com.careerconnect.eligibility;

import com.careerconnect.model.EligibilityResult;
import com.careerconnect.model.PlacementDrive;
import com.careerconnect.model.Student;

/**
 * STRATEGY PATTERN — the variation point.
 * Eligibility rules differ per drive and will change over time (new criteria,
 * instructor overrides, per-company policies). Services depend only on this
 * contract, so a policy can be substituted or recomposed without touching
 * ApplicationService (section 4.3 mandatory pattern).
 */
public interface EligibilityPolicy {
    EligibilityResult evaluate(Student student, PlacementDrive drive);
}

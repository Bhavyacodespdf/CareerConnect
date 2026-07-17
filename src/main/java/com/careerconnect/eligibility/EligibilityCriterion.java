package com.careerconnect.eligibility;

import com.careerconnect.model.PlacementDrive;
import com.careerconnect.model.Student;
import java.util.Optional;

/**
 * One individual rule inside the composite policy.
 * Returns a failure reason when the student does NOT satisfy the rule,
 * or Optional.empty() when the rule is satisfied / not configured.
 */
public interface EligibilityCriterion {
    Optional<String> check(Student student, PlacementDrive drive);
}

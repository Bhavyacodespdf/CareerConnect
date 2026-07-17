package com.careerconnect.eligibility;

import com.careerconnect.model.PlacementDrive;
import com.careerconnect.model.Student;
import java.util.Optional;
import java.util.stream.Collectors;

public class SkillsCriterion implements EligibilityCriterion {
    @Override
    public Optional<String> check(Student student, PlacementDrive drive) {
        var missing = drive.getCriteria().getRequiredSkills().stream()
                .filter(skill -> !student.hasSkill(skill))
                .collect(Collectors.toList());
        if (!missing.isEmpty()) {
            return Optional.of(missing.stream()
                    .map(s -> "Missing required skill: " + s)
                    .collect(Collectors.joining("; ")));
        }
        return Optional.empty();
    }
}

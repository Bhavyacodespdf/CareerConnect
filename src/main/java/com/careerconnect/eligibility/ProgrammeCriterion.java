package com.careerconnect.eligibility;

import com.careerconnect.model.PlacementDrive;
import com.careerconnect.model.Student;
import java.util.Optional;
import java.util.Set;

public class ProgrammeCriterion implements EligibilityCriterion {
    @Override
    public Optional<String> check(Student student, PlacementDrive drive) {
        Set<String> allowed = drive.getCriteria().getAllowedProgrammes();
        if (!allowed.isEmpty() && !allowed.contains(student.getProgramme().trim().toLowerCase())) {
            return Optional.of("Programme not eligible: " + student.getProgramme()
                    + "; allowed programmes: " + allowed);
        }
        return Optional.empty();
    }
}

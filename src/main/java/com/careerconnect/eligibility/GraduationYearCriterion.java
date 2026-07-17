package com.careerconnect.eligibility;

import com.careerconnect.model.PlacementDrive;
import com.careerconnect.model.Student;
import java.util.Optional;

public class GraduationYearCriterion implements EligibilityCriterion {
    @Override
    public Optional<String> check(Student student, PlacementDrive drive) {
        Integer required = drive.getCriteria().getRequiredGraduationYear();
        if (required != null && student.getGraduationYear() != required) {
            return Optional.of("Drive is for graduation year " + required
                    + "; student graduates in " + student.getGraduationYear());
        }
        return Optional.empty();
    }
}

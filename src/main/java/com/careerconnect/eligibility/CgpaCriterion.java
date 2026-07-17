package com.careerconnect.eligibility;

import com.careerconnect.model.PlacementDrive;
import com.careerconnect.model.Student;
import java.util.Optional;

public class CgpaCriterion implements EligibilityCriterion {
    @Override
    public Optional<String> check(Student student, PlacementDrive drive) {
        Double min = drive.getCriteria().getMinCgpa();
        if (min != null && student.getCgpa() < min) {
            return Optional.of("Minimum CGPA required: " + min + "; current CGPA: " + student.getCgpa());
        }
        return Optional.empty();
    }
}

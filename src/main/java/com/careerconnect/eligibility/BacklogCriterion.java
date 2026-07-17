package com.careerconnect.eligibility;

import com.careerconnect.model.PlacementDrive;
import com.careerconnect.model.Student;
import java.util.Optional;

public class BacklogCriterion implements EligibilityCriterion {
    @Override
    public Optional<String> check(Student student, PlacementDrive drive) {
        Integer max = drive.getCriteria().getMaxActiveBacklogs();
        if (max != null && student.getActiveBacklogs() > max) {
            return Optional.of("Maximum active backlogs allowed: " + max
                    + "; current backlogs: " + student.getActiveBacklogs());
        }
        return Optional.empty();
    }
}

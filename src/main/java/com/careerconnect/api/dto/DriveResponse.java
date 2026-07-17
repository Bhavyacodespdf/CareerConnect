package com.careerconnect.api.dto;

import com.careerconnect.model.PlacementDrive;
import java.time.LocalDateTime;
import java.util.Set;

public record DriveResponse(String driveId, String companyId, String role, String location,
                            double packageLpa, LocalDateTime deadline, String status,
                            Double minCgpa, Integer maxActiveBacklogs, Integer requiredGraduationYear,
                            Set<String> allowedProgrammes, Set<String> requiredSkills) {
    public static DriveResponse from(PlacementDrive d) {
        var c = d.getCriteria();
        return new DriveResponse(d.getId(), d.getCompanyId(), d.getRole(), d.getLocation(),
                d.getPackageLpa(), d.getDeadline(), d.getStatus().name(),
                c.getMinCgpa(), c.getMaxActiveBacklogs(), c.getRequiredGraduationYear(),
                c.getAllowedProgrammes(), c.getRequiredSkills());
    }
}

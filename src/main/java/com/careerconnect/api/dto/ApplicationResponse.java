package com.careerconnect.api.dto;

import com.careerconnect.model.Application;
import java.time.LocalDateTime;

public record ApplicationResponse(String applicationId, String studentId, String driveId,
                                  String status, LocalDateTime submittedAt) {
    public static ApplicationResponse from(Application a) {
        return new ApplicationResponse(a.getId(), a.getStudentId(), a.getDriveId(),
                a.getStatus().name(), a.getSubmittedAt());
    }
}

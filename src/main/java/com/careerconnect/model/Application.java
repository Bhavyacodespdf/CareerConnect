package com.careerconnect.model;

import com.careerconnect.exception.ConflictException;
import java.time.LocalDateTime;

/**
 * Entity: one student-drive application. The status transition rule lives here,
 * next to the state it protects — services cannot bypass it.
 */
public class Application {

    private final String id;
    private final String studentId;
    private final String driveId;
    private final LocalDateTime submittedAt;
    private ApplicationStatus status;

    public Application(String id, String studentId, String driveId) {
        this.id = id;
        this.studentId = studentId;
        this.driveId = driveId;
        this.submittedAt = LocalDateTime.now();
        this.status = ApplicationStatus.SUBMITTED;
    }

    /** Invariant (5.3): status may change only through allowed transitions. */
    public void transitionTo(ApplicationStatus target) {
        if (target == null || !status.canTransitionTo(target)) {
            throw new ConflictException("INVALID_STATUS_TRANSITION",
                    "Cannot move application " + id + " from " + status + " to " + target + ".");
        }
        this.status = target;
    }

    public String getId() { return id; }
    public String getStudentId() { return studentId; }
    public String getDriveId() { return driveId; }
    public LocalDateTime getSubmittedAt() { return submittedAt; }
    public ApplicationStatus getStatus() { return status; }
}

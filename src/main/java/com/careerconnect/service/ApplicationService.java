package com.careerconnect.service;

import com.careerconnect.eligibility.EligibilityPolicy;
import com.careerconnect.exception.BusinessRuleException;
import com.careerconnect.exception.ConflictException;
import com.careerconnect.exception.NotFoundException;
import com.careerconnect.model.*;
import com.careerconnect.repository.ApplicationRepository;
import com.careerconnect.repository.DriveRepository;
import com.careerconnect.repository.StudentRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Coordinates eligibility checks, duplicate prevention, and application creation (FR-07..FR-09).
 * Depends only on abstractions (EligibilityPolicy + repositories) — POLYMORPHISM:
 * any policy composition can be injected without changing this class.
 */
public class ApplicationService {

    private final StudentRepository students;
    private final DriveRepository drives;
    private final ApplicationRepository applications;
    private final EligibilityPolicy eligibilityPolicy;
    private final AtomicInteger sequence = new AtomicInteger(500);

    public ApplicationService(StudentRepository students, DriveRepository drives,
                              ApplicationRepository applications, EligibilityPolicy eligibilityPolicy) {
        this.students = students;
        this.drives = drives;
        this.applications = applications;
        this.eligibilityPolicy = eligibilityPolicy;
    }

    /** FR-06: deterministic eligibility with reasons. */
    public EligibilityResult evaluateEligibility(String studentId, String driveId) {
        Student student = requireStudent(studentId);
        PlacementDrive drive = requireDrive(driveId);
        return eligibilityPolicy.evaluate(student, drive);
    }

    /** FR-07: apply only when everything is valid; ordered rule checks. */
    public Application apply(String studentId, String driveId) {
        Student student = requireStudent(studentId);          // 404 path
        PlacementDrive drive = requireDrive(driveId);          // 404 path

        if (!drive.isOpenForApplications(LocalDateTime.now())) // 400 path (T-09)
            throw new BusinessRuleException("DRIVE_CLOSED",
                    "Drive " + driveId + " is closed or its deadline has passed.");

        applications.findByStudentIdAndDriveId(studentId, driveId) // 409 path (T-07)
                .ifPresent(a -> {
                    throw new ConflictException("DUPLICATE_APPLICATION",
                            "Student " + studentId + " has already applied to drive " + driveId + ".");
                });

        EligibilityResult result = eligibilityPolicy.evaluate(student, drive); // 400 path (T-08)
        if (!result.isEligible())
            throw new BusinessRuleException("STUDENT_NOT_ELIGIBLE",
                    "Student " + studentId + " is not eligible for drive " + driveId
                    + ". Reasons: " + result.getReasons());

        String id = "APP-" + sequence.incrementAndGet();
        return applications.save(new Application(id, studentId, driveId));
    }

    /** FR-08 */
    public List<Application> getApplicationsForStudent(String studentId) {
        requireStudent(studentId);
        return applications.findByStudentId(studentId);
    }

    public Application getApplication(String applicationId) {
        return applications.findById(applicationId).orElseThrow(
                () -> new NotFoundException("Application " + applicationId + " not found."));
    }

    /** FR-09: transition validity is enforced inside the Application entity. */
    public Application updateStatus(String applicationId, ApplicationStatus target) {
        Application application = getApplication(applicationId);
        application.transitionTo(target);
        return applications.save(application);
    }

    private Student requireStudent(String id) {
        return students.findById(id).orElseThrow(
                () -> new NotFoundException("Student " + id + " not found."));
    }
    private PlacementDrive requireDrive(String id) {
        return drives.findById(id).orElseThrow(
                () -> new NotFoundException("Drive " + id + " not found."));
    }
}

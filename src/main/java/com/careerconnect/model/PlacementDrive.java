package com.careerconnect.model;

import java.time.LocalDateTime;
import java.util.Objects;

/** Entity: one placement drive published by a company. */
public class PlacementDrive {

    private final String id;
    private final String companyId;
    private final String role;
    private final String location;
    private final double packageLpa;
    private final LocalDateTime deadline;
    private final LocalDateTime createdAt;
    private final EligibilityCriteria criteria;
    private DriveStatus status;

    public PlacementDrive(String id, String companyId, String role, String location,
                          double packageLpa, LocalDateTime deadline, EligibilityCriteria criteria) {
        this.id = requireText(id, "id");
        this.companyId = requireText(companyId, "companyId");
        this.role = requireText(role, "role");
        this.location = location == null ? "" : location.trim();
        if (packageLpa < 0) throw new IllegalArgumentException("packageLpa cannot be negative");
        this.packageLpa = packageLpa;
        this.createdAt = LocalDateTime.now();
        // Invariant (5.3): deadline cannot precede creation date
        if (deadline == null || deadline.isBefore(this.createdAt))
            throw new IllegalArgumentException("deadline cannot precede the drive creation date");
        this.deadline = deadline;
        this.criteria = Objects.requireNonNull(criteria, "criteria must not be null");
        this.status = DriveStatus.OPEN;
    }

    public boolean isOpenForApplications(LocalDateTime now) {
        return status == DriveStatus.OPEN && !now.isAfter(deadline);
    }

    public void close() { this.status = DriveStatus.CLOSED; }

    public String getId() { return id; }
    public String getCompanyId() { return companyId; }
    public String getRole() { return role; }
    public String getLocation() { return location; }
    public double getPackageLpa() { return packageLpa; }
    public LocalDateTime getDeadline() { return deadline; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public EligibilityCriteria getCriteria() { return criteria; }
    public DriveStatus getStatus() { return status; }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank())
            throw new IllegalArgumentException(field + " must not be blank");
        return value.trim();
    }
}

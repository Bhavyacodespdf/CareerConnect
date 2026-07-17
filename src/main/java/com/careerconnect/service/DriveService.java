package com.careerconnect.service;

import com.careerconnect.exception.NotFoundException;
import com.careerconnect.model.Company;
import com.careerconnect.model.EligibilityCriteria;
import com.careerconnect.model.PlacementDrive;
import com.careerconnect.repository.CompanyRepository;
import com.careerconnect.repository.DriveRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import com.careerconnect.exception.ConflictException;
import com.careerconnect.model.DriveStatus;
import java.util.concurrent.atomic.AtomicInteger;

public class DriveService {

    private final CompanyRepository companies;
    private final DriveRepository drives;
    private final AtomicInteger companySeq = new AtomicInteger(0);
    private final AtomicInteger driveSeq = new AtomicInteger(100);

    public DriveService(CompanyRepository companies, DriveRepository drives) {
        this.companies = companies;
        this.drives = drives;
    }

    public Company createCompany(String name, String sector, String description) {
        boolean duplicate = companies.findAll().stream()
                .anyMatch(c -> c.getName().equalsIgnoreCase(name == null ? "" : name.trim()));
        if (duplicate)
            throw new ConflictException("DUPLICATE_COMPANY", "Company '" + name + "' already exists.");
        String id = "CMP-" + String.format("%03d", companySeq.incrementAndGet());
        return companies.save(new Company(id, name, sector, description));
    }

    public PlacementDrive createDrive(String companyId, String role, String location,
                                      double packageLpa, LocalDateTime deadline,
                                      EligibilityCriteria criteria) {
        // Invariant (5.3): a drive must reference an existing company
        companies.findById(companyId).orElseThrow(
                () -> new NotFoundException("Company " + companyId + " not found."));
        String id = "DRV-" + driveSeq.incrementAndGet();
        return drives.save(new PlacementDrive(id, companyId, role, location, packageLpa, deadline, criteria));
    }

    public PlacementDrive getDrive(String id) {
        return drives.findById(id).orElseThrow(
                () -> new NotFoundException("Drive " + id + " not found."));
    }

    public List<PlacementDrive> listDrives() { return drives.findAll(); }

    public Company getCompany(String id) {
        return companies.findById(id).orElseThrow(
                () -> new NotFoundException("Company " + id + " not found."));
    }

    /** FR-05: list drives with optional filters. Null/blank filter = ignore. */
    public List<PlacementDrive> searchDrives(String companyId, String role, String status, String location) {
        return drives.findAll().stream()
                .filter(d -> isBlank(companyId) || d.getCompanyId().equalsIgnoreCase(companyId.trim()))
                .filter(d -> isBlank(role) || d.getRole().toLowerCase().contains(role.trim().toLowerCase()))
                .filter(d -> isBlank(location) || d.getLocation().toLowerCase().contains(location.trim().toLowerCase()))
                .filter(d -> isBlank(status) || d.getStatus() == parseStatus(status))
                .collect(Collectors.toList());
    }

    private static boolean isBlank(String s) { return s == null || s.isBlank(); }

    private static DriveStatus parseStatus(String raw) {
        try {
            return DriveStatus.valueOf(raw.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new com.careerconnect.exception.BusinessRuleException("INVALID_DRIVE_STATUS",
                    "Unknown drive status filter: " + raw);
        }
    }
}

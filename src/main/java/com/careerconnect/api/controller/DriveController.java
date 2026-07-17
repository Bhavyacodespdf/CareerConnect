package com.careerconnect.api.controller;

import com.careerconnect.api.dto.*;
import com.careerconnect.model.EligibilityCriteria;
import com.careerconnect.service.ApplicationService;
import com.careerconnect.service.DriveService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/drives")
public class DriveController {

    private final DriveService driveService;
    private final ApplicationService applicationService;

    public DriveController(DriveService driveService, ApplicationService applicationService) {
        this.driveService = driveService;
        this.applicationService = applicationService;
    }

    /** POST /api/drives -> 201, 400, 404 */
    @PostMapping
    public ResponseEntity<DriveResponse> create(@Valid @RequestBody DriveRequest req) {
        EligibilityCriteria criteria = req.criteria() != null
                ? req.criteria().toDomain()
                : CriteriaDto.unrestricted();
        var drive = driveService.createDrive(req.companyId(), req.role(), req.location(),
                req.packageLpa(), req.deadline(), criteria);
        return ResponseEntity.status(HttpStatus.CREATED).body(DriveResponse.from(drive));
    }

    /** GET /api/drives?companyId=&role=&status=&location= -> 200 (FR-05) */
    @GetMapping
    public List<DriveResponse> list(@RequestParam(required = false) String companyId,
                                    @RequestParam(required = false) String role,
                                    @RequestParam(required = false) String status,
                                    @RequestParam(required = false) String location) {
        return driveService.searchDrives(companyId, role, status, location).stream()
                .map(DriveResponse::from).toList();
    }

    /** GET /api/drives/{driveId} -> 200, 404 */
    @GetMapping("/{driveId}")
    public DriveResponse get(@PathVariable String driveId) {
        return DriveResponse.from(driveService.getDrive(driveId));
    }

    /** GET /api/drives/{driveId}/eligibility/{studentId} -> 200, 404 (FR-06) */
    @GetMapping("/{driveId}/eligibility/{studentId}")
    public EligibilityResponse eligibility(@PathVariable String driveId, @PathVariable String studentId) {
        var result = applicationService.evaluateEligibility(studentId, driveId);
        return EligibilityResponse.from(studentId, driveId, result);
    }

    /** POST /api/drives/{driveId}/applications -> 201, 400, 404, 409 (FR-07, contract 7.2) */
    @PostMapping("/{driveId}/applications")
    public ResponseEntity<ApplicationResponse> apply(@PathVariable String driveId,
                                                     @Valid @RequestBody ApplyRequest req) {
        var application = applicationService.apply(req.studentId(), driveId);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApplicationResponse.from(application));
    }
}

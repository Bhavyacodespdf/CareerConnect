package com.careerconnect.api.controller;

import com.careerconnect.api.dto.ApplicationResponse;
import com.careerconnect.api.dto.StatusUpdateRequest;
import com.careerconnect.exception.BusinessRuleException;
import com.careerconnect.model.ApplicationStatus;
import com.careerconnect.service.ApplicationService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/applications")
public class ApplicationController {

    private final ApplicationService applicationService;

    public ApplicationController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    /** GET /api/applications/{applicationId} -> 200, 404 */
    @GetMapping("/{applicationId}")
    public ApplicationResponse get(@PathVariable String applicationId) {
        return ApplicationResponse.from(applicationService.getApplication(applicationId));
    }

    /** PATCH /api/applications/{applicationId}/status -> 200, 400, 404, 409 (FR-09) */
    @PatchMapping("/{applicationId}/status")
    public ApplicationResponse updateStatus(@PathVariable String applicationId,
                                            @Valid @RequestBody StatusUpdateRequest req) {
        ApplicationStatus target;
        try {
            target = ApplicationStatus.valueOf(req.status().trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BusinessRuleException("UNKNOWN_STATUS",
                    "Unknown application status: " + req.status()
                    + ". Allowed: SUBMITTED, UNDER_REVIEW, SHORTLISTED, SELECTED, REJECTED, WITHDRAWN");
        }
        return ApplicationResponse.from(applicationService.updateStatus(applicationId, target));
    }
}

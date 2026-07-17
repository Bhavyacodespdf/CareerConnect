package com.careerconnect.api.controller;

import com.careerconnect.api.dto.CompanyRequest;
import com.careerconnect.api.dto.CompanyResponse;
import com.careerconnect.service.DriveService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/companies")
public class CompanyController {

    private final DriveService driveService;

    public CompanyController(DriveService driveService) {
        this.driveService = driveService;
    }

    /** POST /api/companies -> 201, 400, 409 */
    @PostMapping
    public ResponseEntity<CompanyResponse> create(@Valid @RequestBody CompanyRequest req) {
        var company = driveService.createCompany(req.name(), req.sector(), req.description());
        return ResponseEntity.status(HttpStatus.CREATED).body(CompanyResponse.from(company));
    }

    /** GET /api/companies/{companyId} -> 200, 404 */
    @GetMapping("/{companyId}")
    public CompanyResponse get(@PathVariable String companyId) {
        return CompanyResponse.from(driveService.getCompany(companyId));
    }
}

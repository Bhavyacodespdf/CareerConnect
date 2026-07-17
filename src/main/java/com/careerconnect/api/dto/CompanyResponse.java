package com.careerconnect.api.dto;

import com.careerconnect.model.Company;

public record CompanyResponse(String companyId, String name, String sector, String description) {
    public static CompanyResponse from(Company c) {
        return new CompanyResponse(c.getId(), c.getName(), c.getSector(), c.getDescription());
    }
}

package com.careerconnect.api.dto;

import jakarta.validation.constraints.NotBlank;

public record CompanyRequest(
        @NotBlank(message = "name must not be blank") String name,
        String sector,
        String description
) {}

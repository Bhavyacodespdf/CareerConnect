package com.careerconnect.api.dto;

import jakarta.validation.constraints.NotBlank;

/** Status sent as text; parsed and validated in the controller so an unknown value maps to 400. */
public record StatusUpdateRequest(@NotBlank(message = "status must not be blank") String status) {}

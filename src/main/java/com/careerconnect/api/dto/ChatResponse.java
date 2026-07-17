package com.careerconnect.api.dto;

import com.careerconnect.service.CareerAssistantService.AssistantAnswer;

public record ChatResponse(String answer, String model, boolean advisory) {
    public static ChatResponse from(AssistantAnswer a) {
        return new ChatResponse(a.answer(), a.model(), a.advisory());
    }
}

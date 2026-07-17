package com.careerconnect.api.controller;

import com.careerconnect.api.dto.ChatRequest;
import com.careerconnect.api.dto.ChatResponse;
import com.careerconnect.service.CareerAssistantService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final CareerAssistantService assistant;

    public ChatController(CareerAssistantService assistant) {
        this.assistant = assistant;
    }

    /** POST /api/chat -> 200, 400, 404, 503 (FR-10..FR-12) */
    @PostMapping
    public ChatResponse chat(@Valid @RequestBody ChatRequest req) {
        return ChatResponse.from(assistant.answer(req.studentId(), req.driveId(), req.message()));
    }
}

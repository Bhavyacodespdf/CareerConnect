package com.careerconnect.service;

import com.careerconnect.chat.ChatClient;
import com.careerconnect.chat.ChatMessage;
import com.careerconnect.eligibility.EligibilityPolicy;
import com.careerconnect.exception.NotFoundException;
import com.careerconnect.model.EligibilityResult;
import com.careerconnect.model.PlacementDrive;
import com.careerconnect.model.Student;
import com.careerconnect.repository.DriveRepository;
import com.careerconnect.repository.StudentRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Builds SAFE prompts: the application (not the LLM) decides eligibility and
 * application state; the LLM only explains verified context (guardrails 8.7).
 * Depends on the ChatClient ABSTRACTION — never on OllamaChatClient directly.
 */
public class CareerAssistantService {

    /** Simple result carrier for the REST layer. */
    public record AssistantAnswer(String answer, String model, boolean advisory) {}

    private static final String SYSTEM_PROMPT = String.join(" ",
            "You are an advisory campus career assistant for a university placement platform.",
            "You must ONLY use the verified context supplied in the user message.",
            "Never invent drives, companies, eligibility outcomes, or application states.",
            "You cannot create, approve, reject, withdraw, or modify applications.",
            "If asked to perform such an action, explain that you are advisory only.",
            "Keep answers concise, practical, and encouraging.");

    private static final List<String> WRITE_INTENT_MARKERS = List.of(
            "approve my", "reject my", "withdraw my", "change my status",
            "update my status", "delete my", "apply for me", "submit my application");

    private final ChatClient chatClient;
    private final StudentRepository students;
    private final DriveRepository drives;
    private final EligibilityPolicy eligibilityPolicy;
    private final String modelName;

    public CareerAssistantService(ChatClient chatClient, StudentRepository students,
                                  DriveRepository drives, EligibilityPolicy eligibilityPolicy,
                                  String modelName) {
        this.chatClient = chatClient;
        this.students = students;
        this.drives = drives;
        this.eligibilityPolicy = eligibilityPolicy;
        this.modelName = modelName;
    }

    public AssistantAnswer answer(String studentId, String driveId, String message) {
        // Guardrail 8.7: reject unsupported write requests WITHOUT calling the LLM
        String lower = message.toLowerCase(Locale.ROOT);
        if (WRITE_INTENT_MARKERS.stream().anyMatch(lower::contains)) {
            return new AssistantAnswer(
                    "I am an advisory assistant and cannot create, approve, reject, or modify "
                    + "applications. Please use the placement portal operations (or contact your "
                    + "placement coordinator) for application actions. I can explain eligibility, "
                    + "suggest preparation topics, or summarize your profile.",
                    modelName, true);
        }

        // Verified, deterministic context assembled by the APPLICATION (guardrail 8.7:
        // minimum required context; 404 if referenced entities do not exist)
        StringBuilder context = new StringBuilder("Verified context:\n");
        Student student = null;
        PlacementDrive drive = null;

        if (studentId != null && !studentId.isBlank()) {
            student = students.findById(studentId.trim()).orElseThrow(
                    () -> new NotFoundException("Student " + studentId + " not found."));
            context.append("- Student: ").append(student.getName())
                    .append(", programme ").append(student.getProgramme())
                    .append(", graduation year ").append(student.getGraduationYear())
                    .append(", CGPA ").append(student.getCgpa())
                    .append(", active backlogs ").append(student.getActiveBacklogs())
                    .append(", skills ").append(student.getSkills()).append("\n");
        }
        if (driveId != null && !driveId.isBlank()) {
            drive = drives.findById(driveId.trim()).orElseThrow(
                    () -> new NotFoundException("Drive " + driveId + " not found."));
            var c = drive.getCriteria();
            context.append("- Drive: ").append(drive.getId())
                    .append(", role ").append(drive.getRole())
                    .append(", location ").append(drive.getLocation())
                    .append(", package ").append(drive.getPackageLpa()).append(" LPA")
                    .append(", deadline ").append(drive.getDeadline())
                    .append(", required skills ").append(c.getRequiredSkills())
                    .append(", min CGPA ").append(c.getMinCgpa())
                    .append(", max backlogs ").append(c.getMaxActiveBacklogs()).append("\n");
        }
        if (student != null && drive != null) {
            // FR-11: the DETERMINISTIC engine decides; the LLM only explains
            EligibilityResult result = eligibilityPolicy.evaluate(student, drive);
            context.append("- Deterministic eligibility result: ")
                    .append(result.isEligible() ? "ELIGIBLE" : "NOT ELIGIBLE")
                    .append("; reasons: ").append(result.getReasons()).append("\n");
        }
        if (student == null && drive == null) {
            context.append("- No student or drive selected. Answer as a general placement FAQ.\n");
        }

        List<ChatMessage> messages = new ArrayList<>();
        messages.add(ChatMessage.system(SYSTEM_PROMPT));
        messages.add(ChatMessage.user(context + "\nUser question: " + message));

        String reply = chatClient.chat(messages);
        if (reply == null || reply.isBlank()) {
            // Section 8.8: empty LLM response -> safe fallback, never fabricate
            return new AssistantAnswer(
                    "The assistant could not generate a response right now. Please try again, "
                    + "or use the eligibility endpoint for a deterministic result.",
                    modelName, true);
        }
        return new AssistantAnswer(reply.trim(), modelName, true);
    }
}

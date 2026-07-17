package com.careerconnect.api.controller;

import com.careerconnect.api.dto.*;
import com.careerconnect.service.ApplicationService;
import com.careerconnect.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService;
    private final ApplicationService applicationService;

    public StudentController(StudentService studentService, ApplicationService applicationService) {
        this.studentService = studentService;
        this.applicationService = applicationService;
    }

    /** POST /api/students -> 201, 400, 409 */
    @PostMapping
    public ResponseEntity<StudentResponse> create(@Valid @RequestBody StudentRequest req) {
        var student = studentService.createStudent(req.name(), req.email(), req.programme(),
                req.graduationYear(), req.cgpa(), req.activeBacklogs(), req.skills());
        return ResponseEntity.status(HttpStatus.CREATED).body(StudentResponse.from(student));
    }

    /** GET /api/students/{studentId} -> 200, 404 */
    @GetMapping("/{studentId}")
    public StudentResponse get(@PathVariable String studentId) {
        return StudentResponse.from(studentService.getStudent(studentId));
    }

    /** PUT /api/students/{studentId} -> 200, 400, 404 (email immutable) */
    @PutMapping("/{studentId}")
    public StudentResponse update(@PathVariable String studentId, @Valid @RequestBody StudentRequest req) {
        var student = studentService.updateStudent(studentId, req.name(), req.programme(),
                req.graduationYear(), req.cgpa(), req.activeBacklogs(), req.skills());
        return StudentResponse.from(student);
    }

    /** GET /api/students/{studentId}/applications -> 200, 404 (FR-08) */
    @GetMapping("/{studentId}/applications")
    public List<ApplicationResponse> applications(@PathVariable String studentId) {
        return applicationService.getApplicationsForStudent(studentId).stream()
                .map(ApplicationResponse::from).toList();
    }
}

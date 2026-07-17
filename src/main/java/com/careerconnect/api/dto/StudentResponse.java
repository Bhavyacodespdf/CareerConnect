package com.careerconnect.api.dto;

import com.careerconnect.model.Student;
import java.util.Set;

public record StudentResponse(String studentId, String name, String email, String programme,
                              int graduationYear, double cgpa, int activeBacklogs, Set<String> skills) {
    public static StudentResponse from(Student s) {
        return new StudentResponse(s.getId(), s.getName(), s.getEmail(), s.getProgramme(),
                s.getGraduationYear(), s.getCgpa(), s.getActiveBacklogs(), s.getSkills());
    }
}

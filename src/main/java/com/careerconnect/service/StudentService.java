package com.careerconnect.service;

import com.careerconnect.exception.ConflictException;
import com.careerconnect.exception.NotFoundException;
import com.careerconnect.model.Student;
import com.careerconnect.repository.StudentRepository;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

public class StudentService {

    private final StudentRepository students;
    private final AtomicInteger sequence = new AtomicInteger(0);

    /** Composition via constructor injection (section 4.2). */
    public StudentService(StudentRepository students) {
        this.students = students;
    }

    public Student createStudent(String name, String email, String programme,
                                 int graduationYear, double cgpa, int backlogs, Set<String> skills) {
        // Invariant (5.3): student email must be unique
        students.findByEmail(email).ifPresent(existing -> {
            throw new ConflictException("DUPLICATE_EMAIL",
                    "A student with email " + email + " already exists (" + existing.getId() + ").");
        });
        String id = "STU-" + String.format("%03d", sequence.incrementAndGet());
        return students.save(new Student(id, name, email, programme, graduationYear, cgpa, backlogs, skills));
    }

    public Student getStudent(String id) {
        return students.findById(id).orElseThrow(
                () -> new NotFoundException("Student " + id + " not found."));
    }

    /** FR-02: update allowed profile fields (email is immutable in this prototype). */
    public Student updateStudent(String id, String name, String programme,
                                 int graduationYear, double cgpa, int backlogs, Set<String> skills) {
        Student student = getStudent(id);
        student.setName(name);
        student.setProgramme(programme);
        student.setGraduationYear(graduationYear);
        student.setCgpa(cgpa);
        student.setActiveBacklogs(backlogs);
        student.replaceSkills(skills);
        return students.save(student);
    }
}

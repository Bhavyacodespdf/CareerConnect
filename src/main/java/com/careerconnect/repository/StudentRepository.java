package com.careerconnect.repository;

import com.careerconnect.model.Student;
import java.util.List;
import java.util.Optional;

/**
 * REPOSITORY PATTERN — storage access separated from services (section 4.3).
 * Services depend on this interface; the in-memory implementation can later be
 * replaced by an H2/JPA implementation without changing any service code.
 */
public interface StudentRepository {
    Student save(Student student);
    Optional<Student> findById(String id);
    Optional<Student> findByEmail(String email);
    List<Student> findAll();
}

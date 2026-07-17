package com.careerconnect.model;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Entity. Owns student profile state; all mutation goes through validated methods
 * (encapsulation requirement, section 4.2).
 */
public class Student {

    private final String id;
    private String name;
    private final String email;          // unique invariant enforced by service+repository
    private String programme;
    private int graduationYear;
    private double cgpa;
    private int activeBacklogs;
    private final Set<String> skills = new LinkedHashSet<>();

    public Student(String id, String name, String email, String programme,
                   int graduationYear, double cgpa, int activeBacklogs, Set<String> skills) {
        this.id = requireText(id, "id");
        this.email = requireEmail(email);
        this.name = requireText(name, "name");
        this.programme = requireText(programme, "programme");
        setGraduationYear(graduationYear);
        setCgpa(cgpa);
        setActiveBacklogs(activeBacklogs);
        if (skills != null) skills.forEach(this::addSkill);
    }

    // ---- controlled state changes ----
    public void setName(String name) { this.name = requireText(name, "name"); }
    public void setProgramme(String programme) { this.programme = requireText(programme, "programme"); }

    public void setGraduationYear(int year) {
        if (year < 2000 || year > 2100)
            throw new IllegalArgumentException("graduationYear must be a realistic year, got: " + year);
        this.graduationYear = year;
    }

    public void setCgpa(double cgpa) {
        if (cgpa < 0.0 || cgpa > 10.0)
            throw new IllegalArgumentException("cgpa must be between 0.0 and 10.0, got: " + cgpa);
        this.cgpa = cgpa;
    }

    public void setActiveBacklogs(int backlogs) {
        if (backlogs < 0)
            throw new IllegalArgumentException("activeBacklogs cannot be negative");
        this.activeBacklogs = backlogs;
    }


    public void replaceSkills(java.util.Set<String> newSkills) {
        this.skills.clear();
        if (newSkills != null) newSkills.forEach(this::addSkill);
    }

    public void addSkill(String skill) {
        this.skills.add(requireText(skill, "skill").trim().toLowerCase());
    }

    // ---- reads ----
    public String getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getProgramme() { return programme; }
    public int getGraduationYear() { return graduationYear; }
    public double getCgpa() { return cgpa; }
    public int getActiveBacklogs() { return activeBacklogs; }
    public Set<String> getSkills() { return Collections.unmodifiableSet(skills); }

    public boolean hasSkill(String skill) {
        return skill != null && skills.contains(skill.trim().toLowerCase());
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank())
            throw new IllegalArgumentException(field + " must not be blank");
        return value.trim();
    }

    private static String requireEmail(String email) {
        String v = requireText(email, "email").toLowerCase();
        if (!v.matches("^[\\w.+-]+@[\\w-]+\\.[\\w.]+$"))
            throw new IllegalArgumentException("email is not valid: " + email);
        return v;
    }

    @Override public boolean equals(Object o) {
        return o instanceof Student s && id.equals(s.id);
    }
    @Override public int hashCode() { return Objects.hash(id); }
}

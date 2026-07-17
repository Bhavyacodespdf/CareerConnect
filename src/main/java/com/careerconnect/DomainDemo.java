package com.careerconnect;

import com.careerconnect.eligibility.*;
import com.careerconnect.exception.BusinessRuleException;
import com.careerconnect.exception.ConflictException;
import com.careerconnect.model.*;
import com.careerconnect.repository.*;
import com.careerconnect.service.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

/**
 * Day 1 + Day 2 checkpoint demonstration (gates D1-C, D1-D, D2-A, D2-B).
 * Runs the complete business core WITHOUT Spring Boot or Ollama —
 * satisfying the Day 2 Gate: "Core placement logic must run without REST or Ollama."
 */
public class DomainDemo {

    private static int pass = 0, fail = 0;

    public static void main(String[] args) {
        // --- Composition root: wire abstractions via constructor injection ---
        StudentRepository studentRepo = new InMemoryStudentRepository();
        CompanyRepository companyRepo = new InMemoryCompanyRepository();
        DriveRepository driveRepo = new InMemoryDriveRepository();
        ApplicationRepository appRepo = new InMemoryApplicationRepository();

        EligibilityPolicy policy = CompositeEligibilityPolicy.standard(); // STRATEGY

        StudentService studentService = new StudentService(studentRepo);
        DriveService driveService = new DriveService(companyRepo, driveRepo);
        ApplicationService appService =
                new ApplicationService(studentRepo, driveRepo, appRepo, policy);

        section("D1-C/D1-D: Entities can be created, stored, and retrieved");
        Student asha = studentService.createStudent("Asha Verma", "asha@example.edu",
                "B.Tech CSE", 2027, 8.4, 0, Set.of("Java", "Spring Boot", "SQL"));
        Student rohan = studentService.createStudent("Rohan Gupta", "rohan@example.edu",
                "B.Tech CSE", 2027, 7.2, 1, Set.of("Java", "Python"));
        check("Student saved and retrieved by ID",
                studentService.getStudent(asha.getId()).getEmail().equals("asha@example.edu"));

        try {
            studentService.createStudent("Fake Asha", "asha@example.edu", "MCA", 2027, 9.0, 0, Set.of());
            check("Duplicate email rejected (T-02)", false);
        } catch (ConflictException e) {
            check("Duplicate email rejected (T-02): " + e.getMessage(), true);
        }

        try {
            new Student("STU-X", "Bad", "bad@example.edu", "MCA", 2027, 11.5, 0, Set.of());
            check("Invalid CGPA rejected by entity validation", false);
        } catch (IllegalArgumentException e) {
            check("Invalid CGPA rejected by entity validation: " + e.getMessage(), true);
        }

        section("Drive creation with invariants");
        Company techNova = driveService.createCompany("TechNova Systems", "IT Services",
                "Product engineering company hiring backend developers.");
        EligibilityCriteria criteria = new EligibilityCriteria(
                7.5, 0, 2027, Set.of("B.Tech CSE", "B.Tech IT"), Set.of("Java", "Spring Boot"));
        PlacementDrive drive = driveService.createDrive(techNova.getId(), "Java Backend Developer",
                "Noida", 12.0, LocalDateTime.now().plusDays(10), criteria);
        check("Drive created referencing existing company", drive.getId() != null);

        try {
            driveService.createDrive("CMP-999", "Ghost Role", "Nowhere", 5.0,
                    LocalDateTime.now().plusDays(5), criteria);
            check("Drive for unknown company rejected (T-03)", false);
        } catch (Exception e) {
            check("Drive for unknown company rejected (T-03): " + e.getMessage(), true);
        }

        section("D2-A: Eligibility Strategy returns reasons (T-04, T-05)");
        EligibilityResult ok = appService.evaluateEligibility(asha.getId(), drive.getId());
        System.out.println("  Asha  -> " + ok);
        check("Eligible student: eligible=true with summary", ok.isEligible() && !ok.getReasons().isEmpty());

        EligibilityResult notOk = appService.evaluateEligibility(rohan.getId(), drive.getId());
        System.out.println("  Rohan -> " + notOk);
        check("Ineligible student: eligible=false with multiple reasons",
                !notOk.isEligible() && notOk.getReasons().size() >= 2);

        section("Strategy substitution evidence (pattern rule, section 4.3)");
        EligibilityPolicy cgpaOnly = new CompositeEligibilityPolicy(List.of(new CgpaCriterion()));
        ApplicationService lenientService =
                new ApplicationService(studentRepo, driveRepo, new InMemoryApplicationRepository(), cgpaOnly);
        EligibilityResult lenient = lenientService.evaluateEligibility(rohan.getId(), drive.getId());
        System.out.println("  Rohan under CGPA-only policy -> " + lenient);
        check("Same student, substituted policy, different outcome pathway",
                !lenient.isEligible() && lenient.getReasons().size() == 1);

        section("D2-B: Application workflow (T-06, T-07, T-08)");
        Application app = appService.apply(asha.getId(), drive.getId());
        check("Eligible application created with status SUBMITTED",
                app.getStatus() == ApplicationStatus.SUBMITTED);

        try {
            appService.apply(asha.getId(), drive.getId());
            check("Duplicate application rejected (T-07)", false);
        } catch (ConflictException e) {
            check("Duplicate application rejected (T-07): " + e.getMessage(), true);
        }

        try {
            appService.apply(rohan.getId(), drive.getId());
            check("Ineligible application rejected (T-08)", false);
        } catch (BusinessRuleException e) {
            check("Ineligible application rejected (T-08)", true);
        }

        section("Status transitions (T-10, T-11)");
        appService.updateStatus(app.getId(), ApplicationStatus.UNDER_REVIEW);
        appService.updateStatus(app.getId(), ApplicationStatus.SHORTLISTED);
        appService.updateStatus(app.getId(), ApplicationStatus.SELECTED);
        check("Valid chain SUBMITTED->UNDER_REVIEW->SHORTLISTED->SELECTED",
                appService.getApplication(app.getId()).getStatus() == ApplicationStatus.SELECTED);

        try {
            appService.updateStatus(app.getId(), ApplicationStatus.SUBMITTED);
            check("Invalid transition SELECTED->SUBMITTED rejected (T-11)", false);
        } catch (ConflictException e) {
            check("Invalid transition SELECTED->SUBMITTED rejected (T-11): " + e.getMessage(), true);
        }

        section("FR-08: Track applications");
        check("Application history retrievable by student",
                appService.getApplicationsForStudent(asha.getId()).size() == 1);

        System.out.printf("%n==== RESULT: %d passed, %d failed ====%n", pass, fail);
        if (fail > 0) System.exit(1);
    }

    private static void section(String title) {
        System.out.println("\n--- " + title + " ---");
    }
    private static void check(String label, boolean condition) {
        System.out.println((condition ? "  [PASS] " : "  [FAIL] ") + label);
        if (condition) pass++; else fail++;
    }
}

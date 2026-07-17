package com.careerconnect.eligibility;

import com.careerconnect.model.EligibilityResult;
import com.careerconnect.model.PlacementDrive;
import com.careerconnect.model.Student;
import java.util.ArrayList;
import java.util.List;

/**
 * STRATEGY (composed): evaluates every configured criterion and collects
 * ALL failure reasons (FR-06: reasons, not just a Boolean).
 * New rules = new EligibilityCriterion implementation + one constructor entry;
 * no change to services or existing criteria (Open/Closed principle).
 */
public class CompositeEligibilityPolicy implements EligibilityPolicy {

    private final List<EligibilityCriterion> criteria;

    public CompositeEligibilityPolicy(List<EligibilityCriterion> criteria) {
        if (criteria == null || criteria.isEmpty())
            throw new IllegalArgumentException("At least one criterion is required");
        this.criteria = List.copyOf(criteria);
    }

    /** Default composition covering all criteria in section 4.1. */
    public static CompositeEligibilityPolicy standard() {
        return new CompositeEligibilityPolicy(List.of(
                new CgpaCriterion(),
                new BacklogCriterion(),
                new ProgrammeCriterion(),
                new GraduationYearCriterion(),
                new SkillsCriterion()
        ));
    }

    @Override
    public EligibilityResult evaluate(Student student, PlacementDrive drive) {
        List<String> failures = new ArrayList<>();
        for (EligibilityCriterion criterion : criteria) {
            criterion.check(student, drive).ifPresent(failures::add);
        }
        if (failures.isEmpty()) {
            return EligibilityResult.eligible(List.of(
                    "All configured criteria satisfied for drive " + drive.getId()
                    + " (" + drive.getRole() + ")"));
        }
        return EligibilityResult.ineligible(failures);
    }
}

package com.careerconnect.model;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Value object: the configurable eligibility rules attached to one drive
 * (assumption 4: one policy configuration per drive).
 * A null/empty field means "no restriction on this dimension".
 */
public class EligibilityCriteria {

    private final Double minCgpa;
    private final Integer maxActiveBacklogs;
    private final Integer requiredGraduationYear;
    private final Set<String> allowedProgrammes;
    private final Set<String> requiredSkills;

    public EligibilityCriteria(Double minCgpa, Integer maxActiveBacklogs, Integer requiredGraduationYear,
                               Set<String> allowedProgrammes, Set<String> requiredSkills) {
        if (minCgpa != null && (minCgpa < 0.0 || minCgpa > 10.0))
            throw new IllegalArgumentException("minCgpa must be between 0.0 and 10.0");
        if (maxActiveBacklogs != null && maxActiveBacklogs < 0)
            throw new IllegalArgumentException("maxActiveBacklogs cannot be negative");
        this.minCgpa = minCgpa;
        this.maxActiveBacklogs = maxActiveBacklogs;
        this.requiredGraduationYear = requiredGraduationYear;
        this.allowedProgrammes = normalize(allowedProgrammes);
        this.requiredSkills = normalize(requiredSkills);
    }

    private static Set<String> normalize(Set<String> in) {
        Set<String> out = new LinkedHashSet<>();
        if (in != null) in.stream().filter(s -> s != null && !s.isBlank())
                          .map(s -> s.trim().toLowerCase()).forEach(out::add);
        return Collections.unmodifiableSet(out);
    }

    public Double getMinCgpa() { return minCgpa; }
    public Integer getMaxActiveBacklogs() { return maxActiveBacklogs; }
    public Integer getRequiredGraduationYear() { return requiredGraduationYear; }
    public Set<String> getAllowedProgrammes() { return allowedProgrammes; }
    public Set<String> getRequiredSkills() { return requiredSkills; }
}

package com.careerconnect.model;

import java.util.Map;
import java.util.Set;

/**
 * Application lifecycle. Allowed transitions (LLD section 5.2):
 * SUBMITTED -> UNDER_REVIEW -> SHORTLISTED -> SELECTED
 *                        \--> REJECTED (from UNDER_REVIEW or SHORTLISTED)
 * SUBMITTED / UNDER_REVIEW -> WITHDRAWN
 */
public enum ApplicationStatus {
    SUBMITTED, UNDER_REVIEW, SHORTLISTED, SELECTED, REJECTED, WITHDRAWN;

    private static final Map<ApplicationStatus, Set<ApplicationStatus>> ALLOWED = Map.of(
            SUBMITTED,    Set.of(UNDER_REVIEW, WITHDRAWN),
            UNDER_REVIEW, Set.of(SHORTLISTED, REJECTED, WITHDRAWN),
            SHORTLISTED,  Set.of(SELECTED, REJECTED),
            SELECTED,     Set.of(),
            REJECTED,     Set.of(),
            WITHDRAWN,    Set.of()
    );

    public boolean canTransitionTo(ApplicationStatus target) {
        return ALLOWED.get(this).contains(target);
    }
}

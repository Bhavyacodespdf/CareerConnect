package com.careerconnect.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Value/result object: eligibility outcome with explanatory reasons (FR-06). */
public class EligibilityResult {

    private final boolean eligible;
    private final List<String> reasons;

    private EligibilityResult(boolean eligible, List<String> reasons) {
        this.eligible = eligible;
        this.reasons = Collections.unmodifiableList(new ArrayList<>(reasons));
    }

    public static EligibilityResult eligible(List<String> satisfiedSummary) {
        return new EligibilityResult(true, satisfiedSummary);
    }

    public static EligibilityResult ineligible(List<String> failureReasons) {
        return new EligibilityResult(false, failureReasons);
    }

    public boolean isEligible() { return eligible; }
    public List<String> getReasons() { return reasons; }

    @Override public String toString() {
        return "eligible=" + eligible + ", reasons=" + reasons;
    }
}

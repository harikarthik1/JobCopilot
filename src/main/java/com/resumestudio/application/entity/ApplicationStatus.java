package com.resumestudio.application.entity;

import java.util.EnumSet;
import java.util.Set;

public enum ApplicationStatus {
    DRAFTED,
    APPLIED,
    SCREENING,
    INTERVIEW_SCHEDULED,
    OFFER,
    REJECTED;

    public Set<ApplicationStatus> allowedTransitions() {
        return switch (this) {
            case DRAFTED -> EnumSet.of(APPLIED);
            case APPLIED -> EnumSet.of(SCREENING, REJECTED);
            case SCREENING -> EnumSet.of(INTERVIEW_SCHEDULED, REJECTED);
            case INTERVIEW_SCHEDULED -> EnumSet.of(OFFER, REJECTED);
            case OFFER, REJECTED -> EnumSet.noneOf(ApplicationStatus.class);
        };
    }

    public boolean canTransitionTo(ApplicationStatus target) {
        return target != null && allowedTransitions().contains(target);
    }
}

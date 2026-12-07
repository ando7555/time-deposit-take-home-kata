package org.ikigaidigital.domain;

/** The interest policy of each plan type. A new plan is added here. */
final class InterestPolicies {

    private static final InterestPolicy BASIC = new AgeBasedInterestPolicy(0.01, 30);
    private static final InterestPolicy STUDENT = new AgeBasedInterestPolicy(0.03, 30, 366);
    private static final InterestPolicy PREMIUM = new AgeBasedInterestPolicy(0.05, 45);
    private static final InterestPolicy NO_INTEREST = (deposit, asOfDate) -> 0;

    private InterestPolicies() {
    }

    static InterestPolicy forPlanType(String planType) {
        return switch (planType) {
            case "basic" -> BASIC;
            case "student" -> STUDENT;
            case "premium" -> PREMIUM;
            default -> NO_INTEREST;
        };
    }
}

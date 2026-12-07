package org.ikigaidigital.domain;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Pays a fixed annual rate while the deposit's age lies strictly between two limits, in days. */
record AgeBasedInterestPolicy(double annualRate, long olderThanDays, long youngerThanDays) implements InterestPolicy {

    private static final int MONTHS_PER_YEAR = 12;

    AgeBasedInterestPolicy(double annualRate, long olderThanDays) {
        this(annualRate, olderThanDays, Long.MAX_VALUE);
    }

    @Override
    public double monthlyInterest(TimeDeposit deposit, LocalDate asOfDate) {
        long age = ChronoUnit.DAYS.between(deposit.getOpenedDate(), asOfDate);
        if (age <= olderThanDays || age >= youngerThanDays) {
            return 0;
        }
        return deposit.getBalance() * annualRate / MONTHS_PER_YEAR;
    }
}

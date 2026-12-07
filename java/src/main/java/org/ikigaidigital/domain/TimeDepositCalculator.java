package org.ikigaidigital.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

public class TimeDepositCalculator {

    public void updateBalance(List<TimeDeposit> deposits, LocalDate asOfDate) {
        for (TimeDeposit deposit : deposits) {
            applyInterest(deposit, asOfDate);
        }
    }

    private void applyInterest(TimeDeposit deposit, LocalDate asOfDate) {
        double interest = InterestPolicies.forPlanType(deposit.getPlanType()).monthlyInterest(deposit, asOfDate);

        deposit.setBalance(deposit.getBalance() + roundToCents(interest));
        // Checked before rounding: interest below half a cent adds nothing but still records the date.
        if (interest > 0) {
            deposit.setLastInterestAppliedDate(asOfDate);
        }
    }

    /**
     * Uses new BigDecimal(double), not BigDecimal.valueOf: it rounds the exact binary value, and the
     * two give different cents for some balances.
     */
    private static double roundToCents(double amount) {
        return new BigDecimal(amount).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }
}

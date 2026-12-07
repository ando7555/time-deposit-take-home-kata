package org.ikigaidigital.application;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Read model of a deposit with its withdrawals. Interest calculation uses the domain TimeDeposit instead. */
public record TimeDepositDetails(
        int id,
        String planType,
        BigDecimal balance,
        LocalDate openedDate,
        LocalDate lastInterestAppliedDate,
        List<Withdrawal> withdrawals) {

    public record Withdrawal(int id, BigDecimal amount, LocalDate date) {
    }
}

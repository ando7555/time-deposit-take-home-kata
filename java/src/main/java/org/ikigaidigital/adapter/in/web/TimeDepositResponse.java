package org.ikigaidigital.adapter.in.web;

import io.swagger.v3.oas.annotations.media.Schema;
import org.ikigaidigital.application.TimeDepositDetails;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Schema(name = "TimeDeposit")
record TimeDepositResponse(
        int id,
        @Schema(example = "basic") String planType,
        @Schema(example = "1234567.00") BigDecimal balance,
        LocalDate openedDate,
        @Schema(nullable = true, description = "Null until the deposit first earns interest")
        LocalDate lastInterestAppliedDate,
        List<WithdrawalResponse> withdrawals) {

    @Schema(name = "Withdrawal")
    record WithdrawalResponse(int id, @Schema(example = "250.50") BigDecimal amount, LocalDate date) {
    }

    static TimeDepositResponse from(TimeDepositDetails deposit) {
        return new TimeDepositResponse(
                deposit.id(),
                deposit.planType(),
                deposit.balance(),
                deposit.openedDate(),
                deposit.lastInterestAppliedDate(),
                deposit.withdrawals().stream()
                        .map(withdrawal -> new WithdrawalResponse(withdrawal.id(), withdrawal.amount(), withdrawal.date()))
                        .toList());
    }
}

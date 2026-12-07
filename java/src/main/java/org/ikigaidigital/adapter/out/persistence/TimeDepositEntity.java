package org.ikigaidigital.adapter.out.persistence;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import org.ikigaidigital.application.TimeDepositDetails;
import org.ikigaidigital.domain.TimeDeposit;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "timeDeposits")
class TimeDepositEntity {

    @Id
    private Integer id;
    private String planType;
    private LocalDate openedDate;
    private LocalDate lastInterestAppliedDate;
    private BigDecimal balance;

    @OneToMany(mappedBy = "timeDeposit")
    @OrderBy("id")
    private List<WithdrawalEntity> withdrawals;

    protected TimeDepositEntity() {
    }

    TimeDeposit toDomain() {
        return new TimeDeposit(id, planType, balance.doubleValue(), openedDate, lastInterestAppliedDate);
    }

    TimeDepositDetails toDetails() {
        return new TimeDepositDetails(id, planType, balance, openedDate, lastInterestAppliedDate,
                withdrawals.stream().map(WithdrawalEntity::toDetails).toList());
    }

    void updateInterestFrom(TimeDeposit deposit) {
        // Adding doubles can leave noise such as 10167.710000000001; the column holds whole cents.
        balance = BigDecimal.valueOf(deposit.getBalance()).setScale(2, RoundingMode.HALF_UP);
        lastInterestAppliedDate = deposit.getLastInterestAppliedDate();
    }
}

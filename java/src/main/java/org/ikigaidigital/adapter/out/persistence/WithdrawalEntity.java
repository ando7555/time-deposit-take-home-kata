package org.ikigaidigital.adapter.out.persistence;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.ikigaidigital.application.TimeDepositDetails;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "withdrawals")
class WithdrawalEntity {

    @Id
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "timeDepositId")
    private TimeDepositEntity timeDeposit;

    private BigDecimal amount;
    private LocalDate date;

    protected WithdrawalEntity() {
    }

    TimeDepositDetails.Withdrawal toDetails() {
        return new TimeDepositDetails.Withdrawal(id, amount, date);
    }
}

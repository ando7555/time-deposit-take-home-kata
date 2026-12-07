package org.ikigaidigital.application.port.out;

import org.ikigaidigital.application.TimeDepositDetails;
import org.ikigaidigital.domain.TimeDeposit;

import java.util.List;

public interface TimeDepositRepository {

    List<TimeDepositDetails> findAllWithWithdrawals();

    /** Locks every deposit until the surrounding transaction ends. */
    List<TimeDeposit> findAllForUpdate();

    /** Saves the balance and last interest date of deposits loaded with {@link #findAllForUpdate()}. */
    void saveInterest(List<TimeDeposit> deposits);
}

package org.ikigaidigital.domain;

import java.time.LocalDate;

/** How a plan earns interest. Implement this for a plan whose rules do not fit an existing policy. */
interface InterestPolicy {

    /** Returns one month of unrounded interest, or zero when the deposit earns nothing. */
    double monthlyInterest(TimeDeposit deposit, LocalDate asOfDate);
}

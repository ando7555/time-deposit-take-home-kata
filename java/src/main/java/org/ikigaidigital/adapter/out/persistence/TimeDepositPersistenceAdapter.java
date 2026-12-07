package org.ikigaidigital.adapter.out.persistence;

import org.ikigaidigital.application.TimeDepositDetails;
import org.ikigaidigital.application.port.out.TimeDepositRepository;
import org.ikigaidigital.domain.TimeDeposit;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
class TimeDepositPersistenceAdapter implements TimeDepositRepository {

    private final TimeDepositJpaRepository jpaRepository;

    TimeDepositPersistenceAdapter(TimeDepositJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public List<TimeDepositDetails> findAllWithWithdrawals() {
        return jpaRepository.findAllWithWithdrawals().stream().map(TimeDepositEntity::toDetails).toList();
    }

    @Override
    public List<TimeDeposit> findAllForUpdate() {
        return jpaRepository.findAllForUpdate().stream().map(TimeDepositEntity::toDomain).toList();
    }

    @Override
    public void saveInterest(List<TimeDeposit> deposits) {
        // The entities are already managed by the current transaction, so this runs no extra
        // selects and Hibernate writes the changed rows on commit.
        deposits.forEach(deposit -> jpaRepository.getReferenceById(deposit.getId()).updateInterestFrom(deposit));
    }
}

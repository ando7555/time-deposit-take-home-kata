package org.ikigaidigital.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Characterisation tests: every expected balance is a literal recorded from the original
 * production calculator.
 */
class TimeDepositCalculatorTest {

    private static final LocalDate AS_OF_DATE = LocalDate.of(2025, 6, 30);
    private static final LocalDate PREVIOUS_INTEREST_DATE = LocalDate.of(2025, 5, 31);

    private final TimeDepositCalculator calculator = new TimeDepositCalculator();

    @ParameterizedTest(name = "{0} deposit of {1} aged {2} days becomes {3}")
    @CsvSource({
            "basic,   1234567.00, 31,  1235595.81",
            "basic,   1234567.00, 400, 1235595.81",
            "student, 10000.00,   31,  10025.00",
            "student, 10000.00,   365, 10025.00",
            "premium, 10000.00,   46,  10041.67",
            "premium, 10000.00,   400, 10041.67"
    })
    void addsOneMonthOfInterestAndRecordsTheDate(String planType, double balance, int ageInDays, double expectedBalance) {
        TimeDeposit deposit = depositAged(ageInDays, planType, balance);

        calculator.updateBalance(List.of(deposit), AS_OF_DATE);

        assertThat(deposit.getBalance()).isEqualTo(expectedBalance);
        assertThat(deposit.getLastInterestAppliedDate()).isEqualTo(AS_OF_DATE);
    }

    @ParameterizedTest(name = "{0} deposit aged {1} days earns nothing")
    @CsvSource({
            "basic,   -1",
            "basic,   30",
            "student, 30",
            "student, 366",
            "premium, 31",
            "premium, 45",
            "unknown, 100",
            "BASIC,   100"
    })
    void leavesDepositUntouchedWhenItEarnsNoInterest(String planType, int ageInDays) {
        TimeDeposit deposit = depositAged(ageInDays, planType, 10000.00);

        calculator.updateBalance(List.of(deposit), AS_OF_DATE);

        assertThat(deposit.getBalance()).isEqualTo(10000.00);
        assertThat(deposit.getLastInterestAppliedDate()).isEqualTo(PREVIOUS_INTEREST_DATE);
    }

    /**
     * The first three are exact ties in binary and round up. The last three look like ties in
     * decimal (0.015, 0.025, 0.075) but the double is slightly below the tie, so production rounds
     * them down. Moving the arithmetic to BigDecimal would change those balances.
     */
    @ParameterizedTest(name = "{0} deposit of {1} becomes {2}")
    @CsvSource({
            "basic,   150.00, 150.13",
            "student, 50.00,  50.13",
            "premium, 30.00,  30.13",
            "student, 6.00,   6.01",
            "student, 10.00,  10.02",
            "premium, 18.00,  18.07"
    })
    void roundsTheExactDoubleValueOfTheInterestHalfUp(String planType, double balance, double expectedBalance) {
        TimeDeposit deposit = depositAged(50, planType, balance);

        calculator.updateBalance(List.of(deposit), AS_OF_DATE);

        assertThat(deposit.getBalance()).isEqualTo(expectedBalance);
    }

    @Test
    void recordsTheDateEvenWhenTheInterestRoundsToZero() {
        TimeDeposit deposit = depositAged(50, "basic", 1.00);

        calculator.updateBalance(List.of(deposit), AS_OF_DATE);

        assertThat(deposit.getBalance()).isEqualTo(1.00);
        assertThat(deposit.getLastInterestAppliedDate()).isEqualTo(AS_OF_DATE);
    }

    @Test
    void doesNotRecordTheDateForAnEligibleDepositWithZeroBalance() {
        TimeDeposit deposit = depositAged(50, "basic", 0.00);

        calculator.updateBalance(List.of(deposit), AS_OF_DATE);

        assertThat(deposit.getBalance()).isEqualTo(0.00);
        assertThat(deposit.getLastInterestAppliedDate()).isEqualTo(PREVIOUS_INTEREST_DATE);
    }

    @Test
    void addsInterestAgainWhenRunTwiceForTheSameDate() {
        TimeDeposit deposit = depositAged(60, "premium", 10000.00);

        calculator.updateBalance(List.of(deposit), AS_OF_DATE);
        calculator.updateBalance(List.of(deposit), AS_OF_DATE);

        assertThat(deposit.getBalance()).isEqualTo(10083.51);
    }

    @Test
    void updatesEachDepositByItsOwnPlan() {
        TimeDeposit basic = depositAged(100, "basic", 10000.00);
        TimeDeposit student = depositAged(100, "student", 10000.00);
        TimeDeposit premium = depositAged(100, "premium", 10000.00);

        calculator.updateBalance(List.of(basic, student, premium), AS_OF_DATE);

        assertThat(List.of(basic, student, premium))
                .extracting(TimeDeposit::getBalance)
                .containsExactly(10008.33, 10025.00, 10041.67);
    }

    private static TimeDeposit depositAged(int ageInDays, String planType, double balance) {
        return new TimeDeposit(1, planType, balance, AS_OF_DATE.minusDays(ageInDays), PREVIOUS_INTEREST_DATE);
    }
}

package org.ikigaidigital.adapter.in.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.ikigaidigital.application.port.in.GetTimeDepositsUseCase;
import org.ikigaidigital.application.port.in.UpdateBalancesUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/time-deposits")
@Tag(name = "Time deposits")
class TimeDepositController {

    private final GetTimeDepositsUseCase getTimeDeposits;
    private final UpdateBalancesUseCase updateBalances;
    private final Clock clock;

    TimeDepositController(GetTimeDepositsUseCase getTimeDeposits, UpdateBalancesUseCase updateBalances, Clock clock) {
        this.getTimeDeposits = getTimeDeposits;
        this.updateBalances = updateBalances;
        this.clock = clock;
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Retrieve all time deposits with their withdrawals")
    List<TimeDepositResponse> getTimeDeposits() {
        return getTimeDeposits.getTimeDeposits().stream().map(TimeDepositResponse::from).toList();
    }

    @PostMapping("/update-balances")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(
            summary = "Add one month of interest to all eligible time deposits",
            description = "Every call adds interest again, including repeated calls for the same date.")
    void updateBalances(
            @Parameter(description = "Date used to work out each deposit's age. Defaults to today (UTC).")
            @RequestParam(required = false) LocalDate asOfDate) {
        updateBalances.updateBalances(asOfDate != null ? asOfDate : LocalDate.now(clock));
    }
}

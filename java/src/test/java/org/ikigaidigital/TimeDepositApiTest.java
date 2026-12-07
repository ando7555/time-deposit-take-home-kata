package org.ikigaidigital;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Runs the whole application against PostgreSQL, without the demo seed data. */
@SpringBootTest(properties = "spring.flyway.locations=classpath:db/migration")
@AutoConfigureMockMvc
class TimeDepositApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void emptyTables() {
        jdbcTemplate.execute("TRUNCATE \"timeDeposits\", \"withdrawals\"");
    }

    @Test
    void returnsAllDepositsWithTheirWithdrawals() throws Exception {
        insertDeposit(1, "basic", "2025-01-01", "2025-05-31", "1234567.00");
        insertDeposit(2, "student", "2025-06-01", null, "500.50");
        insertWithdrawal(1, 1, "100.00", "2025-02-01");
        insertWithdrawal(2, 1, "250.50", "2025-03-01");

        mockMvc.perform(get("/time-deposits"))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        [
                          {
                            "id": 1,
                            "planType": "basic",
                            "balance": 1234567.00,
                            "openedDate": "2025-01-01",
                            "lastInterestAppliedDate": "2025-05-31",
                            "withdrawals": [
                              {"id": 1, "amount": 100.00, "date": "2025-02-01"},
                              {"id": 2, "amount": 250.50, "date": "2025-03-01"}
                            ]
                          },
                          {
                            "id": 2,
                            "planType": "student",
                            "balance": 500.50,
                            "openedDate": "2025-06-01",
                            "lastInterestAppliedDate": null,
                            "withdrawals": []
                          }
                        ]
                        """, JsonCompareMode.STRICT));
    }

    @Test
    void updatesAllBalancesAsOfTheGivenDate() throws Exception {
        insertDeposit(1, "basic", "2025-01-01", null, "1234567.00");
        insertDeposit(2, "premium", "2025-01-01", null, "10000.00");
        insertDeposit(3, "premium", "2025-02-01", null, "10000.00");
        insertWithdrawal(1, 2, "100.00", "2025-02-01");

        mockMvc.perform(post("/time-deposits/update-balances").param("asOfDate", "2025-02-16"))
                .andExpect(status().isNoContent());

        assertStored(1, "1235595.81", "2025-02-16");
        assertStored(2, "10041.67", "2025-02-16");
        assertStored(3, "10000.00", null);
    }

    @Test
    void usesTodayWhenNoDateIsGiven() throws Exception {
        insertDeposit(1, "basic", "2025-05-30", null, "10000.00");
        insertDeposit(2, "basic", "2025-05-31", null, "10000.00");

        mockMvc.perform(post("/time-deposits/update-balances")).andExpect(status().isNoContent());

        assertStored(1, "10008.33", "2025-06-30");
        assertStored(2, "10000.00", null);
    }

    @Test
    void doesNotLoseInterestWhenUpdatesRunConcurrently() throws Exception {
        insertDeposit(1, "premium", "2025-01-01", null, "10000.00");
        Callable<Integer> update = () -> mockMvc.perform(post("/time-deposits/update-balances"))
                .andReturn().getResponse().getStatus();

        ExecutorService executor = Executors.newFixedThreadPool(8);
        try {
            for (Future<Integer> response : executor.invokeAll(Collections.nCopies(8, update))) {
                assertThat(response.get()).isEqualTo(204);
            }
        } finally {
            executor.shutdown();
        }

        assertStored(1, "10338.24", "2025-06-30");
    }

    @Test
    void openApiContractContainsExactlyTwoEndpoints() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths.length()").value(2))
                .andExpect(jsonPath("$.paths['/time-deposits'].length()").value(1))
                .andExpect(jsonPath("$.paths['/time-deposits'].get").exists())
                .andExpect(jsonPath("$.paths['/time-deposits/update-balances'].length()").value(1))
                .andExpect(jsonPath("$.paths['/time-deposits/update-balances'].post").exists());
    }

    private void insertDeposit(int id, String planType, String openedDate, String lastInterestAppliedDate, String balance) {
        jdbcTemplate.update("""
                INSERT INTO "timeDeposits" ("id", "planType", "openedDate", "lastInterestAppliedDate", "balance")
                VALUES (?, ?, ?::date, ?::date, ?::numeric)
                """, id, planType, openedDate, lastInterestAppliedDate, balance);
    }

    private void insertWithdrawal(int id, int timeDepositId, String amount, String date) {
        jdbcTemplate.update("""
                INSERT INTO "withdrawals" ("id", "timeDepositId", "amount", "date")
                VALUES (?, ?, ?::numeric, ?::date)
                """, id, timeDepositId, amount, date);
    }

    private void assertStored(int id, String expectedBalance, String expectedLastInterestAppliedDate) {
        Map<String, Object> stored = jdbcTemplate.queryForMap("""
                SELECT "balance"::text, "lastInterestAppliedDate"::text FROM "timeDeposits" WHERE "id" = ?
                """, id);

        assertThat(stored)
                .containsEntry("balance", expectedBalance)
                .containsEntry("lastInterestAppliedDate", expectedLastInterestAppliedDate);
    }

    @TestConfiguration(proxyBeanMethods = false)
    static class TestConfig {

        @Bean
        @ServiceConnection
        PostgreSQLContainer postgres() {
            return new PostgreSQLContainer("postgres:16-alpine");
        }

        @Bean
        @Primary
        Clock fixedClock() {
            return Clock.fixed(Instant.parse("2025-06-30T12:00:00Z"), ZoneOffset.UTC);
        }
    }
}

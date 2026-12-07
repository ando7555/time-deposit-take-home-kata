# Time deposits (Java)

A Spring Boot service around the existing `TimeDepositCalculator`, with PostgreSQL storage and two
REST endpoints. Assumptions are in [ASSUMPTIONS.md](../ASSUMPTIONS.md) and AI usage is in
[AI_USAGE.md](../AI_USAGE.md).

## Run it

You need JDK 17 or later, Maven and Docker. From this folder:

```bash
docker compose up -d --wait
mvn spring-boot:run
```

The first start creates the tables and adds seven demo deposits. Run `docker compose down -v` to
start again from a clean database.

## Call the endpoints with Swagger

Open <http://localhost:8080/swagger-ui.html>. The contract itself is at
<http://localhost:8080/v3/api-docs>.

1. Expand **GET /time-deposits**, then click **Try it out** and **Execute** to see the deposits.
2. Expand **POST /time-deposits/update-balances** and click **Try it out**. Leave `asOfDate` empty to
   use today, or enter a date such as `2026-12-31`. Click **Execute**. The response is `204 No Content`.
3. Run the GET again to see the new balances.

The same calls with curl:

```bash
curl http://localhost:8080/time-deposits
curl -X POST http://localhost:8080/time-deposits/update-balances
curl -X POST "http://localhost:8080/time-deposits/update-balances?asOfDate=2026-12-31"
```

On a fresh database, the first update without a date gives:

| id | Plan | Age in days | Before | After |
|----|------|-------------|--------|-------|
| 1 | basic | 100 | 1234567.00 | 1235595.81 |
| 2 | basic | 10 | 5000.00 | 5000.00 |
| 3 | student | 200 | 10000.00 | 10025.00 |
| 4 | student | 400 | 10000.00 | 10000.00 |
| 5 | premium | 90 | 10000.00 | 10041.67 |
| 6 | premium | 40 | 10000.00 | 10000.00 |
| 7 | internal | 100 | 750.00 | 750.00 |

## Test it

```bash
mvn test
```

Docker must be running, because the API tests start PostgreSQL with Testcontainers.

- `TimeDepositCalculatorTest` was written against the original calculator before any refactoring. It
  asserts literal balances, including the age limits and the rounding of individual cents.
- `TimeDepositApiTest` runs the whole application, from request to a real database.

## Structure

```
domain                    TimeDeposit, TimeDepositCalculator and the interest policies (plain Java)
application               TimeDepositService and the read model
  port.in                 use cases offered to the web layer
  port.out                repository the application needs
adapter.in.web            REST controller and response
adapter.out.persistence   JPA entities and repository
config                    beans for the calculator and the clock
```

Dependencies point inwards: adapters depend on the application, and the application on the domain.

**Adding or changing a plan.** `InterestPolicies` maps each plan type to an `InterestPolicy`. A plan
with a fixed rate and age limits is one more `AgeBasedInterestPolicy`. Anything more complex, such as
tiered rates, is a new `InterestPolicy` implementation. `TimeDepositCalculator` does not change.

**Why the calculation still uses `double`.** Moving it to `BigDecimal` changes results. A student
deposit of 6.00 earns 0.01 today and would earn 0.02.

**Concurrent updates.** An update locks the deposits it reads, so two simultaneous calls run one
after the other and neither loses the other's interest.

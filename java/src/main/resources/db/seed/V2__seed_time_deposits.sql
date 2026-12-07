-- Opened dates are relative to the day the database is created, so the demo always has deposits
-- on both sides of each plan's age limits.
INSERT INTO "timeDeposits" ("id", "planType", "openedDate", "lastInterestAppliedDate", "balance") VALUES
    (1, 'basic',    CURRENT_DATE - 100, NULL,              1234567.00),
    (2, 'basic',    CURRENT_DATE - 10,  NULL,              5000.00),
    (3, 'student',  CURRENT_DATE - 200, CURRENT_DATE - 30, 10000.00),
    (4, 'student',  CURRENT_DATE - 400, CURRENT_DATE - 60, 10000.00),
    (5, 'premium',  CURRENT_DATE - 90,  NULL,              10000.00),
    (6, 'premium',  CURRENT_DATE - 40,  NULL,              10000.00),
    (7, 'internal', CURRENT_DATE - 100, NULL,              750.00);

INSERT INTO "withdrawals" ("id", "timeDepositId", "amount", "date") VALUES
    (1, 1, 500.00, CURRENT_DATE - 50),
    (2, 1, 250.50, CURRENT_DATE - 20),
    (3, 5, 100.00, CURRENT_DATE - 15);

CREATE TABLE "timeDeposits" (
    "id"                      INTEGER PRIMARY KEY,
    "planType"                VARCHAR(50)    NOT NULL,
    "openedDate"              DATE           NOT NULL,
    "lastInterestAppliedDate" DATE,
    "balance"                 NUMERIC(15, 2) NOT NULL
);

CREATE TABLE "withdrawals" (
    "id"            INTEGER PRIMARY KEY,
    "timeDepositId" INTEGER        NOT NULL REFERENCES "timeDeposits" ("id"),
    "amount"        NUMERIC(15, 2) NOT NULL,
    "date"          DATE           NOT NULL
);

CREATE INDEX "withdrawalsTimeDepositId" ON "withdrawals" ("timeDepositId");

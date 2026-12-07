# Assumptions

**Changing the starter classes.** The brief fixes the calculator's behaviour but does not say whether
its code may change. I assumed it may be moved and restructured as long as the `updateBalance`
signature and results stay the same, because the design also has to be extensible.

**Running the update twice.** Nothing says what happens if the endpoint is called twice in the same
month. I assumed every call adds another month of interest, because the calculator never reads
`lastInterestAppliedDate`. Whoever schedules the call must make it once a month.

**Past and future dates.** No range is given for the date parameter. I assumed any valid date is
allowed, since the calculator accepts any date. An earlier date can therefore move
`lastInterestAppliedDate` backwards.

**"Today".** No time zone is given. I used UTC, so the result does not depend on where the server runs.

**Withdrawals and the balance.** The brief does not say whether withdrawals reduce the balance. I
assumed the stored balance already reflects them, because the calculator does not know about
withdrawals. They are only returned by the retrieval endpoint.

**Withdrawal fields in the response.** The brief lists `withdrawals` without its fields. I return `id`,
`amount` and `date`, and leave out `timeDepositId` because each withdrawal is nested in its deposit.

**Decimal precision.** The tables say only "Decimal". I used `NUMERIC(15, 2)`: whole cents, and at most
15 digits, which a `double` can hold without losing a cent. The calculator's result is rounded to cents
when stored, which only removes floating-point noise such as `10167.710000000001`.

**Update response.** No response is specified. I return `204 No Content`, and the new balances are
available from the retrieval endpoint.

**All or nothing.** The brief does not cover a failure halfway through an update. I run each update in
one transaction, so either every deposit is updated or none is.

**Data volume.** Both endpoints work on all deposits, so I assumed the number is small enough to load
at once and added no paging or batching.

**Security.** The brief does not mention authentication, so there is none.

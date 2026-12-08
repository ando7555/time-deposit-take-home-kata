# AI usage

## Agent setup

A single agent: Claude in the Claude app, with a cloud workspace where it could edit files and run
Maven, Docker and git. There were no sub-agents.

The agent was given the assignment email, including its advice on how to approach the test, and worked
in this order:

1. Read the brief and the starter code.
2. Ran the original calculator to record its results, and wrote them down as tests with literal values.
3. Refactored the calculator with those tests in place, then compared the old and new versions on
   20 million random deposits. There were no differences. That comparison was a throwaway script and
   is not in this repository.
4. Built the persistence and web layers, with API tests against PostgreSQL.
5. Introduced four bugs on purpose (no row lock, no save, different rounding, ignored date) and checked
   that the tests caught each one.
6. Started the application and called both endpoints.

## Model

Claude Opus 5.5

## Cost

Claude Pro subscription, 75 PLN per month. There was no separate API spend, and the token count is not known.

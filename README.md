# java21-eu-fintech-patterns

75 Java 21 patterns covering core data structures & algorithms, payment concurrency, double-entry ledgers, SEPA Instant, ISO 20022, PostgreSQL reconciliation, and DORA/AML auditability.

Built through daily morning practice targeting backend and payment engineering roles in the Netherlands (Adyen, Mollie, ING, Rabobank, ASN Bank, Nationale-Nederlanden).

## Progress

- **Completed:** `0 / 75`
- **Cadence:** 1–2 paired patterns every morning (one core algorithm + one Java 21 / European FinTech pattern)
- **Full Checklist:** [`PATTERNS.md`](./PATTERNS.md)

## Repository Layout

```text
src/
  main/java/patterns/
    dsa/          # Part A: Patterns 01–35 (core data structures, trees, graphs, DP)
    payments/     # Part B: Patterns 36–60 (Java 21, concurrency, locking, ledgers)
    eu_fintech/   # Part C: Patterns 61–75 (SEPA Instant, ISO 20022, VoP, AML, DORA)
  test/java/patterns/
sql/              # PostgreSQL window, locking, and reconciliation queries
docs/adr/         # Short Architecture Decision Records (trade-offs per pattern)
```

## Engineering Conventions

- **Vanilla Java 21 core:** Keep `patterns.*` free of heavy framework wiring so concurrency, locking, and domain modeling stay transparent.
- **Exact money:** Minor units (`long`) or `BigDecimal` with `RoundingMode.HALF_EVEN`—never `float` or `double`.
- **Tests & trade-offs:** Every pattern pairs edge-case JUnit 5 tests with a short ADR note explaining the design choice.

## Companion Repositories (Planned)

- **System Design** *(coming soon)* — Payment architecture case studies, ledger scaling, multi-region failover, and settlement flows.
- **AI Engineering** *(coming soon)* — LLM workflows, RAG, evaluation harnesses, and applied AI tooling in Java/Python.

## License

MIT — see [`LICENSE`](./LICENSE).

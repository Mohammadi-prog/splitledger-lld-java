# SplitLedger — Group Expense Splitting & Debt Simplification Engine

**Live Application:** [https://splitledger-lld-java-2.onrender.com](https://splitledger-lld-java-2.onrender.com)


A production-oriented Java 21 & Spring Boot backend system implementing Splitwise's core expense splitting and minimum-cash-flow debt settlement engine.

## Engineering Highlights
- **Zero Floating-Point Errors:** All monetary calculations execute in integer paise (`long`), eliminating IEEE 754 rounding bugs.
- **Greedy Debt Simplification (`O(N log N)`):** Uses dual Max-Heaps (`PriorityQueue`) to minimize total settlement transactions across group members.
- **SOLID & Design Patterns:** Built using the **Strategy Pattern** for extensible split types (Equal, Exact, Percentage) and layered Controller-Service architecture.
- **Unit Tested:** Verified with JUnit 5 test suites covering multi-payer advances, odd-paise remainder distribution, and mismatch validation.

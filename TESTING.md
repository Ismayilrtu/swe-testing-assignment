# Testing Strategy — Quick-Calc (Java / Spring Boot)

This document describes the testing approach for the Quick-Calc Spring Boot project, explains what was and was not tested, and explicitly connects the strategy to the concepts covered in Lecture 3 of the Advanced Software Engineering module.

---

## 1. Testing Strategy

### What Was Tested

The testing effort is split across two files serving distinct purposes:

**`CalculatorServiceTest.java` (Unit Tests)** targets every method of `CalculatorService` in complete isolation — no Spring context is loaded, and the service is instantiated directly with `new CalculatorService()`. Every public method (`add`, `subtract`, `multiply`, `divide`, `evaluate`) has multiple tests. Edge cases covered include:

- **Division by zero** — confirmed to throw `ArithmeticException` with the message `"Cannot divide by zero"`.
- **Negative numbers** — tested as both operands and results.
- **Decimal values** — `assertEquals(expected, actual, delta)` is used for floating-point comparisons to avoid false failures from IEEE 754 representation.
- **Very large numbers** — addition and multiplication with `1e15` values confirm no silent precision loss.
- **Invalid operator** — `evaluate()` is confirmed to throw `IllegalArgumentException` for unrecognised operators.

**`CalculatorControllerIntegrationTest.java` (Integration Tests)** uses `@SpringBootTest` + `MockMvc` to load the full application context and exercise the complete HTTP → Controller → Service → JSON response pipeline. Eight flows are tested: all four arithmetic operations, division by zero error response (HTTP 400), clear endpoint, unsupported operator error, and decimal division result.

### What Was Not Tested

The DTO classes (`CalculationRequest`, `CalculationResponse`) were not independently unit-tested — they are plain data holders with no logic. No performance or load tests were written; all operations are synchronous O(1) arithmetic with no I/O. End-to-end browser or HTTP client tests (e.g., Postman automated collections or REST-assured) were not included — `MockMvc` already exercises the full Spring pipeline including serialisation and HTTP status codes, which is sufficient for this scope.

---

## 2. Lecture Concepts Applied

### 2.1 The Testing Pyramid

The Testing Pyramid recommends many fast unit tests at the base, fewer integration tests in the middle, and minimal slow end-to-end tests at the apex.

| Layer         | Count | File                                          |
|---------------|-------|-----------------------------------------------|
| Unit          | 25    | `CalculatorServiceTest.java`                  |
| Integration   | 8     | `CalculatorControllerIntegrationTest.java`    |
| End-to-End    | 0     | *(MockMvc covers the full Spring pipeline)*   |

Unit tests dominate because they require no Spring context, run in milliseconds, and pinpoint failures to a single method. Integration tests are fewer but verify the complete HTTP lifecycle. The absence of a dedicated E2E layer is a deliberate trade-off — `@SpringBootTest` with `MockMvc` already tests the application end-to-end within the JVM.

### 2.2 Black-Box vs White-Box Testing

**Unit tests** (`CalculatorServiceTest`) use a **white-box** approach. With full visibility of `CalculatorService.java`'s source code, tests were designed to target specific internal branches. For example, knowing that `divide()` contains an explicit `if (b == 0)` guard motivated two dedicated tests — one asserting the exception type and one asserting the exact message — to ensure 100% branch coverage of that path. Similarly, the `evaluate()` switch statement motivated tests for each case and the `default` branch.

**Integration tests** (`CalculatorControllerIntegrationTest`) use a **black-box** approach. Each test sends a raw HTTP POST with a JSON body to the endpoint and asserts the HTTP status code and JSON response fields. The tests have no knowledge of how `CalculatorController` internally delegates to `CalculatorService`, how Spring deserialises the request body, or which method handles routing. They only verify observable inputs and outputs — exactly as an external API consumer would.

### 2.3 Functional vs Non-Functional Testing

All tests in this suite are **functional tests** — they verify that the application produces correct outputs for given inputs:

- Arithmetic correctness (all four operations return the right number).
- Error behaviour (`divide(5, 0)` throws; the API returns HTTP 400 with an error message).
- State management (the `/clear` endpoint returns `0.0` and `"Cleared"`).

**Non-functional concerns** were intentionally excluded. Response time benchmarks, concurrent request load tests, memory profiling, and security penetration tests are all non-functional concerns that are not relevant for a single-developer, local-use calculator at this stage. If the API were deployed to production, tools such as JMeter (load testing) and OWASP ZAP (security) would become appropriate.

### 2.4 Regression Testing

The automated test suite serves as a **regression safety net** for all future changes. Because every arithmetic method has explicit tests with known expected values, any future modification — refactoring the `evaluate` switch, changing how `divide` handles zero, or adding a new `modulo` operation — will immediately cause a failing test if existing behaviour breaks.

The recommended workflow for contributors is:

1. Run `mvn test` before any changes to confirm a green baseline.
2. Make the change.
3. Run `mvn test` again — any newly failing test immediately identifies the regression.
4. Fix the regression or deliberately update the test if the behaviour change is intentional.

Because tests are organised into `@Nested` classes (`AdditionTests`, `DivisionTests`, etc.) with `@DisplayName` annotations, Maven's Surefire test report names failing tests descriptively (e.g., `"divide() > throws ArithmeticException when dividing by zero"`), making regressions easy to trace without reading the full source diff.

---

## 3. Test Results Summary

All tests pass with `mvn test` using JUnit 5 + Spring Boot Test.

| Test Name                                                              | Type        | Status  |
|------------------------------------------------------------------------|-------------|---------|
| add() — adds two positive integers: 5 + 3 = 8                         | Unit        | ✅ Pass |
| add() — adds a positive and a negative: 10 + (-4) = 6                 | Unit        | ✅ Pass |
| add() — adds two negatives: (-7) + (-3) = -10                         | Unit        | ✅ Pass |
| add() — adds decimal numbers: 0.1 + 0.2 ≈ 0.3                         | Unit        | ✅ Pass |
| add() — adds very large numbers: 1e15 + 1e15 = 2e15                   | Unit        | ✅ Pass |
| subtract() — basic: 10 - 4 = 6                                        | Unit        | ✅ Pass |
| subtract() — result is negative: 3 - 10 = -7                          | Unit        | ✅ Pass |
| subtract() — subtract zero: 5 - 0 = 5                                 | Unit        | ✅ Pass |
| subtract() — identical numbers: 7 - 7 = 0                             | Unit        | ✅ Pass |
| multiply() — two positives: 6 × 7 = 42                                | Unit        | ✅ Pass |
| multiply() — by zero: 99 × 0 = 0                                      | Unit        | ✅ Pass |
| multiply() — two negatives: (-3) × (-4) = 12                          | Unit        | ✅ Pass |
| multiply() — large numbers: 1000 × 1000 = 1,000,000                   | Unit        | ✅ Pass |
| multiply() — by -1 negates value: 42 × -1 = -42                       | Unit        | ✅ Pass |
| divide() — basic: 12 / 3 = 4                                          | Unit        | ✅ Pass |
| divide() — decimal result: 7 / 2 = 3.5                                | Unit        | ✅ Pass |
| divide() — zero divided by number: 0 / 5 = 0                          | Unit        | ✅ Pass |
| divide() — negative dividend: (-9) / 3 = -3                           | Unit        | ✅ Pass |
| divide() — throws ArithmeticException on divide by zero               | Unit        | ✅ Pass |
| divide() — repeating decimal: 1 / 3 ≈ 0.3333                          | Unit        | ✅ Pass |
| evaluate() — dispatches addition: 2 + 3 = 5                           | Unit        | ✅ Pass |
| evaluate() — dispatches subtraction: 10 - 4 = 6                       | Unit        | ✅ Pass |
| evaluate() — dispatches multiplication: 3 * 4 = 12                    | Unit        | ✅ Pass |
| evaluate() — dispatches division: 10 / 2 = 5                          | Unit        | ✅ Pass |
| evaluate() — throws for unsupported operator                          | Unit        | ✅ Pass |
| Integration 1 — Addition: POST {5, +, 3} → 8.0                        | Integration | ✅ Pass |
| Integration 2 — Subtraction: POST {10, -, 4} → 6.0                    | Integration | ✅ Pass |
| Integration 3 — Multiplication: POST {6, *, 7} → 42.0                 | Integration | ✅ Pass |
| Integration 4 — Division: POST {9, /, 3} → 3.0                        | Integration | ✅ Pass |
| Integration 5 — Division by zero → HTTP 400 + error message           | Integration | ✅ Pass |
| Integration 6 — Clear → result 0.0, expression "Cleared"              | Integration | ✅ Pass |
| Integration 7 — Unsupported operator → HTTP 400 + error message       | Integration | ✅ Pass |
| Integration 8 — Decimal division: POST {7, /, 2} → 3.5                | Integration | ✅ Pass |

**Total: 33 tests — 33 passed, 0 failed.**

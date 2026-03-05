# Quick-Calc

A lightweight, fully-tested REST calculator API built with **Java 17 and Spring Boot** for the **Advanced Software Engineering** practical assignment (Lecture 3 — Software Engineering & Testing). Quick-Calc exposes a clean JSON API for addition, subtraction, multiplication, and division, with graceful error handling for edge cases such as division by zero. The project enforces a strict separation of concerns — all arithmetic logic lives in `CalculatorService.java` (a plain Spring service) and is completely decoupled from the HTTP layer in `CalculatorController.java`, making every method independently unit-testable without loading a Spring context.

---

## Table of Contents

- [Project Description](#project-description)
- [Setup Instructions](#setup-instructions)
- [How to Run Tests](#how-to-run-tests)
- [API Reference](#api-reference)
- [Testing Framework Research](#testing-framework-research)
- [Project Structure](#project-structure)
- [Version History](#version-history)

---

## Project Description

Quick-Calc is a Spring Boot REST API calculator. Clients send a JSON body with two operands and an operator, and receive the computed result. The core logic is a pure-Java service class with no framework dependency, making it trivially testable with plain JUnit 5. Integration tests use Spring's `MockMvc` to exercise the full HTTP pipeline.

| Operation      | Operator | Example Request Body                        |
|----------------|----------|---------------------------------------------|
| Addition       | `+`      | `{ "a": 5, "operator": "+", "b": 3 }`       |
| Subtraction    | `-`      | `{ "a": 10, "operator": "-", "b": 4 }`      |
| Multiplication | `*`      | `{ "a": 6, "operator": "*", "b": 7 }`       |
| Division       | `/`      | `{ "a": 9, "operator": "/", "b": 3 }`       |
| Clear          | —        | POST `/api/calc/clear` (no body)            |

---

## Setup Instructions

### Prerequisites

- **Java 17** or higher — download from [adoptium.net](https://adoptium.net)
- **Maven 3.8+** — download from [maven.apache.org](https://maven.apache.org) (or use the included wrapper)

### Installation & Run

```bash
# 1. Clone the repository
git clone https://github.com/yourusername/swe-testing-assignment.git
cd swe-testing-assignment

# 2. Build the project
mvn clean install -DskipTests

# 3. Run the application
mvn spring-boot:run
```

The API will be available at `http://localhost:8080/api/calc`.

### Example API call (using curl)

```bash
curl -X POST http://localhost:8080/api/calc/evaluate \
  -H "Content-Type: application/json" \
  -d '{"a": 5, "operator": "+", "b": 3}'
```

Response:
```json
{ "result": 8.0, "expression": "5.0 + 3.0 = 8.0", "error": null }
```

---

## How to Run Tests

All unit and integration tests are executed with a single command:

```bash
mvn test
```

Maven will compile the project, run all JUnit 5 tests, and print a full pass/fail report to the terminal. To run only unit tests:

```bash
mvn test -Dtest=CalculatorServiceTest
```

To run only integration tests:

```bash
mvn test -Dtest=CalculatorControllerIntegrationTest
```

---

## API Reference

### `POST /api/calc/evaluate`

**Request body:**
```json
{ "a": 10, "operator": "/", "b": 2 }
```

**Success response (200):**
```json
{ "result": 5.0, "expression": "10.0 / 2.0 = 5.0", "error": null }
```

**Error response (400) — division by zero:**
```json
{ "result": 0.0, "expression": null, "error": "Cannot divide by zero" }
```

### `POST /api/calc/clear`

**Response (200):**
```json
{ "result": 0.0, "expression": "Cleared", "error": null }
```

---

## Testing Framework Research

### JUnit 5 vs TestNG — A Comparative Analysis

**JUnit 5** (released 2017) is the de-facto standard testing framework for the Java ecosystem. It is modularised into three sub-projects — JUnit Platform (launcher), JUnit Jupiter (new programming model), and JUnit Vintage (backwards compatibility) — meaning teams can adopt it incrementally. JUnit 5 introduces significant improvements over JUnit 4: `@Nested` classes for hierarchical test organisation, `@DisplayName` for human-readable test names, `@ParameterizedTest` for data-driven tests, and `assertThrows` for exception assertions. It is the default framework bundled with `spring-boot-starter-test`, requiring zero additional configuration. One limitation is that JUnit 5 does not natively support parallel test execution as conveniently as some alternatives, though this is configurable.

**TestNG** was originally created to address limitations of JUnit 3/4 and introduced features that JUnit 5 has since adopted: data providers (`@DataProvider`), dependency between test methods (`dependsOnMethods`), and native parallel execution configured through an XML suite file. TestNG's grouping mechanism (`@Test(groups = "integration")`) offers fine-grained control over which tests run in a given environment. However, TestNG is not natively integrated into Spring Boot's test starter — using it requires additional Maven dependencies and configuration. Its XML-based test suite configuration, while powerful, adds boilerplate that is unnecessary for projects of this scope.

**Final Choice:** **JUnit 5** was selected for three reasons. First, it is pre-integrated into `spring-boot-starter-test` with zero setup. Second, `@Nested` classes combined with `@DisplayName` produce a well-organised, readable test report that maps directly to the assignment's requirement for clear test naming. Third, Spring's `MockMvc` and `@SpringBootTest` are designed and documented primarily around JUnit 5, making the integration test layer straightforward to implement.

---

## Project Structure

```
swe-testing-assignment/
├── src/
│   ├── main/
│   │   ├── java/com/quickcalc/
│   │   │   ├── QuickCalcApplication.java      # Spring Boot entry point
│   │   │   ├── CalculatorService.java         # Core arithmetic logic
│   │   │   ├── CalculatorController.java      # REST controller (input layer)
│   │   │   ├── CalculationRequest.java        # Request DTO
│   │   │   └── CalculationResponse.java       # Response DTO
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/com/quickcalc/
│           ├── CalculatorServiceTest.java              # Unit tests (25 tests)
│           └── CalculatorControllerIntegrationTest.java # Integration tests (8 tests)
├── pom.xml
├── README.md
├── TESTING.md
└── .gitignore
```

---

## Version History

| Version | Description |
|---------|-------------|
| v1.0.0  | Initial release — Spring Boot REST API, JUnit 5 unit & integration tests, documentation |

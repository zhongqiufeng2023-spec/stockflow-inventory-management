## Stockflow – Testing Guide

### Prerequisites
- JDK 17 installed and `JAVA_HOME` set
- Gradle Wrapper (use the provided `gradlew`/`gradlew.bat`)
- Optional: Docker for local Redis (`compose.yaml`) – not required to run unit tests

### Test Types in This Project
- Unit tests: pure Java/Mockito tests for services and helpers
- Controller tests: MockMvc standalone tests (no Spring context startup)
- Repository tests: `@DataJpaTest` using in-memory H2 (PostgreSQL mode with `timestamptz` compatibility)
- Query Spec Builder tests: pure unit tests covering sorting/pagination/specification builders

### How to Run
- Run all tests
  - Windows (PowerShell): `./gradlew.bat test`
  - macOS/Linux: `./gradlew test`

- Run tests and generate JaCoCo report
  - Windows: `./gradlew.bat test jacocoTestReport`
  - macOS/Linux: `./gradlew test jacocoTestReport`
  - Open coverage report: `build/reports/jacoco/html/index.html`

- Enforce coverage thresholds
  - `./gradlew test jacocoTestReport jacocoTestCoverageVerification`

- Run a single test class or a single test method
  - Class: `./gradlew test --tests "com.elec5619.stockflow.service.implemantation.OrderServiceImplTest"`
  - Method: `./gradlew test --tests "*OrderServiceImplTest.search_ShouldBuildPredicates"`

### Repository Tests (H2) Configuration
Repository tests are annotated with `@DataJpaTest` and run using H2 in PostgreSQL compatibility mode. To support PostgreSQL's `timestamptz`, H2 is configured with an init domain.

- Typical H2 JDBC URL used in tests (set via test properties):
  - `jdbc:h2:mem:testdb;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH;INIT=CREATE DOMAIN IF NOT EXISTS TIMESTAMPTZ AS TIMESTAMP`

- Ensure H2 dependency is present (already configured in `build.gradle` for test scope):
  - `testImplementation "com.h2database:h2"`

### Redis (Optional)
Redis is used by some services (e.g., access/role cache). Unit and controller tests mock Redis interactions, so Redis is not required to run tests. If you want a local Redis for manual runs:

- Start Redis (Docker):
  - `docker compose -f compose.yaml up -d`
- Stop:
  - `docker compose -f compose.yaml down`

### JaCoCo Coverage
- Reports: `build/reports/jacoco/html/index.html`
- Metrics:
  - Instruction coverage: executed bytecode instructions vs total
  - Branch coverage: conditional branches taken vs total (e.g., if/else/switch)
- Note on Spring Data JPA interfaces: repository interfaces have little/no bytecode; their coverage is inherently low. To make query logic measurable, this project includes pure Java Query Spec Builders with extensive unit tests.

### Troubleshooting
- Build uses Java 17: verify `java -version` is 17 and `JAVA_HOME` points to JDK 17
- Clean and retry: `./gradlew clean test`
- H2 errors (e.g., `timestamptz`): check the JDBC URL includes `INIT=CREATE DOMAIN IF NOT EXISTS TIMESTAMPTZ AS TIMESTAMP`
- Missing required entity fields during repo tests: ensure all non-nullable fields are set when creating entities in tests
- MockMvc standalone and authentication: tests use a custom argument resolver for `@AuthenticationPrincipal` where needed; no full Spring Security context is required

### Useful Gradle Flags
- Show full logs: `--info` or `--stacktrace`
- Run without daemon: `--no-daemon`

### Outputs
- Test results: `build/reports/tests/test/index.html`
- Coverage report: `build/reports/jacoco/html/index.html`



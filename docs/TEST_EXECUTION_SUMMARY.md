# Test execution summary - HR Management System automation

All figures below come from the saved report [reports/regression-execution-report.html](reports/regression-execution-report.html).

| Item | Value |
|------|-------|
| Suite | `testng.xml` (HR Management System - Regression Suite) |
| Run date | 2026-12-20, 05:15 (UTC) |
| Executed / Passed / Failed / Skipped | 109 / 109 / 0 / 0 |
| Duration | 148.1 s |
| Browser | Chromium 158.0.8127.0 (headless shell), ChromeDriver 158.0.8127.91 |
| Java / Selenium / TestNG | OpenJDK 21.0.13.1 / Selenium 4.27.0 / TestNG 7.5 |
| How it was started | `scripts/run-without-maven.sh testng.xml` (Maven Central was unreachable in the build environment) |
| Application | `app/` served by the framework's embedded server |

The report header says "headless: false" because the headless flag was passed as a browser argument in this environment; the browser did run headless.

## Results by class

| Class | Executions | Passed | Failed |
|-------|-----------:|-------:|-------:|
| LoginTests | 17 | 17 | 0 |
| DashboardTests | 6 | 6 | 0 |
| AddEmployeeTests | 17 | 17 | 0 |
| ViewEmployeeTests | 5 | 5 | 0 |
| EditEmployeeTests | 8 | 8 | 0 |
| DeleteEmployeeTests | 7 | 7 | 0 |
| SearchEmployeeTests | 15 | 15 | 0 |
| FormValidationTests | 34 | 34 | 0 |
| **Total** | **109** | **109** | **0** |

Earlier in the build, the 15-test smoke suite (`testng-smoke.xml`) also passed.

## Checks that the tests can detect problems

| Check | What was done | Outcome |
|-------|---------------|---------|
| Intentional failure | Ran `testng-failure-demo.xml` (expects total 99, real total is 8) | 1 failed as designed; screenshot saved in `failure-demo/screenshots/`; failed row in `failure-demo/reports/execution-report.html` |
| Seeded defect | Changed the salary maximum check in `app/js/validators.js` from 10,000,000 to 20,000,000, ran `FormValidationTests`, then restored the file | 34 executed, 33 passed, 1 failed (`salary-above-maximum`), as expected |

## Not covered by this run

* `mvn clean test` (Maven Central was not reachable; the POM was only checked for well-formedness).
* Firefox and Edge.
* TestNG's own `index.html` / `emailable-report.html` (the TestNG package used here lacks a bundled jQuery file; Maven's TestNG 7.10.2 produces them under `target/surefire-reports`).

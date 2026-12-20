# HR Management System - Selenium Automation Framework

A complete test-automation project for a working HR web application (**PeopleDesk**).
It contains the application under test **and** a Selenium WebDriver + TestNG + Maven framework built with the Page Object Model.

| | |
|---|---|
| Language / build | Java 17+, Maven |
| Automation | Selenium WebDriver 4.27, TestNG |
| Pattern | Page Object Model, data-driven tests (CSV + DataProviders), listeners |
| Application | HTML, CSS, JavaScript (no backend, data kept in browser `localStorage`) |
| Reports | Custom HTML execution report with failure screenshots, plus the standard Surefire/TestNG reports |
| Result of the last verified run | **109 executions, 109 passed, 0 failed** (see [Verified results](#verified-results)) |

![Dashboard](docs/screenshots/03-dashboard.png)

## What is tested

The application has: login and logout, dashboard, add / view / edit / delete employee, search and filter, and form validation.

| Area | Test class | Executions |
|------|------------|-----------:|
| Login, logout, session and route protection | `LoginTests` | 17 |
| Dashboard figures and navigation | `DashboardTests` | 6 |
| Add employee (positive and boundary values) | `AddEmployeeTests` | 17 |
| View employee | `ViewEmployeeTests` | 5 |
| Edit employee | `EditEmployeeTests` | 8 |
| Delete employee | `DeleteEmployeeTests` | 7 |
| Search and department filter | `SearchEmployeeTests` | 15 |
| Form validation (29 invalid-data rows from CSV, plus 5 more) | `FormValidationTests` | 34 |
| **Total** | | **109** |

Every test method has an ID such as `TC_VAL_001`. The full list is in [docs/TEST_CASES.md](docs/TEST_CASES.md).

## Project structure

```
hr-management-system-automation/
├── app/                         The HR web application (open app/index.html, or see "Run the app")
│   ├── index.html               Login
│   ├── dashboard.html, employees.html, employee-form.html, employee-view.html
│   ├── css/styles.css
│   └── js/                      storage, auth, validators, ui + one script per page
├── src/test/java/com/hrms/automation/
│   ├── base/                    BaseTest (setup/teardown), DriverFactory, DriverHolder
│   ├── config/                  ConfigReader (config.properties and -D overrides)
│   ├── pages/                   Page objects: Login, Dashboard, EmployeeList, EmployeeForm, EmployeeView
│   ├── tests/                   TestNG test classes
│   ├── listeners/               TestListener (screenshot on failure), HtmlSummaryReporter (HTML report)
│   ├── model/, utils/           Employee test data, data factory, CSV reader, embedded app server, screenshot helpers
│   └── demo/                    FailureDemoTest (intentionally failing, kept out of the main suite)
├── src/test/resources/          config.properties and testdata/*.csv
├── testng.xml                   Full regression suite
├── testng-smoke.xml             Smoke suite (tests tagged "smoke")
├── testng-failure-demo.xml      One intentionally failing test, to show screenshot-on-failure
├── pom.xml
├── scripts/                     run-without-maven.sh, generate_test_case_list.py
└── docs/                        TEST_CASES.md, TEST_EXECUTION_SUMMARY.md, INTERVIEW_GUIDE.md, screenshots/, reports/, failure-demo/
```

## Prerequisites

* JDK 17 or newer (`java -version`)
* Maven 3.9 or newer (`mvn -version`)
* Google Chrome (Selenium Manager downloads the matching ChromeDriver automatically; an internet connection is needed on the first run)

## Run the tests

```bash
# Full regression suite (headless Chrome by default)
mvn clean test

# Smoke suite only
mvn clean test -DsuiteXmlFile=testng-smoke.xml

# Watch the browser while the tests run
mvn clean test -Dheadless=false

# Another browser
mvn clean test -Dbrowser=firefox

# Demonstrate screenshot-on-failure (this ONE test is supposed to fail)
mvn clean test -DsuiteXmlFile=testng-failure-demo.xml
```

You do not have to start the application: the framework serves the `app/` folder itself on a free local port.
To test a deployed copy instead, pass `-Dbase.url=https://your-host`.

### Reports and screenshots

| What | Where after a run |
|------|-------------------|
| HTML execution report with failure screenshots | `target/reports/execution-report.html` |
| Standard Surefire / TestNG reports | `target/surefire-reports/index.html`, `emailable-report.html` |
| Failure screenshots | `target/screenshots/` |

Open `target/reports/execution-report.html` in a browser. A saved copy of a real run is in [docs/reports/](docs/reports/regression-execution-report.html).

## Run the app yourself

Demo login: **admin** / **Admin@123**

```bash
# Option 1: double-click app/index.html
# Option 2: any static server, for example
python3 -m http.server 8080 --directory app      # then open http://localhost:8080
```

The 8 seeded employees are re-created whenever the browser's local storage is empty, which is how each automated test starts from a known state.

## How the framework works

* **Page Object Model** - each screen has one class in `pages/`. Tests contain assertions only; locators and clicks live in the page objects.
* **Isolation** - `BaseTest` starts a fresh browser and a clean application state for every test method, so tests can run in any order.
* **Explicit waits only** - no `Thread.sleep` and no implicit waits.
* **Configuration** - `config.properties`; any key can be overridden with `-Dkey=value`.
* **Data-driven testing** - invalid logins and 29 invalid employee records come from CSV files in `src/test/resources/testdata/`; boundary values use TestNG `@DataProvider`.
* **Screenshot on failure** - `TestListener` saves a PNG and links it in the HTML report.
* **Suites** - tests carry `smoke`, `regression` and `negative` groups.

## Verified results

These numbers come from a real execution, not from estimates. The full run is summarised in [docs/TEST_EXECUTION_SUMMARY.md](docs/TEST_EXECUTION_SUMMARY.md): **109 executed, 109 passed, 0 failed, 0 skipped (148 seconds)**.

Two checks show the tests can actually fail:

1. **Intentional failure** - `testng-failure-demo.xml` was run; the test failed as designed and produced a screenshot ([docs/failure-demo/](docs/failure-demo/reports/execution-report.html)).
2. **Seeded defect** - the application's salary limit was temporarily changed from 10,000,000 to 20,000,000; exactly one validation test failed (the "salary above maximum" case), then the change was reverted.

**What was not executed in the build environment:** `mvn clean test` itself. The environment could not reach Maven Central, so the suite was compiled and run with `scripts/run-without-maven.sh` using the same source code and the same `testng.xml`, with Selenium 4.27.0, TestNG 7.5 (the `pom.xml` asks for 7.10.2), JDK 21 and Chromium/ChromeDriver 158 in headless mode. The `pom.xml` was checked for well-formedness only. Please run `mvn clean test` once on your machine and keep your own report. Firefox and Edge were not executed either.

## Known limits

* The application stores data in the browser (`localStorage`); there is no server or database, so data is per browser.
* The join-date field is a native date input, so its value is set through JavaScript in the page object (typing into date inputs depends on the OS locale).
* Tests run sequentially. `ThreadLocal` driver handling is in place if you want to add parallel execution later.

## Upload to GitHub

Create an **empty** repository named `hr-management-system-automation` on GitHub first (no README, no .gitignore), then:

```bash
cd hr-management-system-automation
git init
git add .
git commit -m "Add HR Management System with Selenium TestNG automation framework"
git branch -M main
git remote add origin https://github.com/<your-username>/hr-management-system-automation.git
git push -u origin main
```

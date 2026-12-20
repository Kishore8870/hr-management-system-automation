# Interview guide - HR Management System automation

## 60-second pitch

"I built a small HR web application and an automation framework for it. The framework uses Java, Selenium WebDriver, TestNG and Maven with the Page Object Model. It has 109 test executions covering login and logout, employee add, view, edit and delete, search and validation. Invalid-data tests are data-driven from CSV files. A listener takes a screenshot when a test fails, and a custom reporter creates an HTML report. I also checked that the tests can fail: I ran one deliberately failing test and I changed a validation rule in the app to confirm a test caught it."

## Resume bullets (all true for this repository)

* Built a Selenium WebDriver, TestNG and Maven automation framework using the Page Object Model; 109 automated test executions across login, employee CRUD, search and form validation.
* Implemented data-driven negative testing (29 invalid-data scenarios from CSV), boundary-value tests, screenshot-on-failure and a custom HTML execution report.
* Verified test effectiveness with a seeded-defect check and an intentional-failure run.

## Five-minute demo script

1. Open `app/index.html`, sign in with admin / Admin@123, show the dashboard and add an employee with an invalid phone number to show validation.
2. Open `LoginPage.java` and `LoginTests.java`: locators in the page object, assertions in the test.
3. Run `mvn clean test -DsuiteXmlFile=testng-smoke.xml -Dheadless=false` and let the browser run.
4. Open `target/reports/execution-report.html`.
5. Run `mvn clean test -DsuiteXmlFile=testng-failure-demo.xml` and show the failure screenshot in the report.

## Questions you should be ready for

**Why Page Object Model?** Locators and page actions live in one place per screen. If a locator changes, I fix one class, not every test.

**Why explicit waits?** `Thread.sleep` makes tests slow and still flaky. Explicit waits continue as soon as the condition is true and fail with a clear timeout when it is not.

**How are tests independent?** `BaseTest` starts a new browser per test method and the app re-creates its seed data when local storage is empty, so no test depends on another.

**How does data-driven testing work here?** TestNG `@DataProvider` methods read CSV files (`invalid-logins.csv`, `invalid-employees.csv`). One test method runs once per row, and the report shows each row.

**How do you test a date input?** Typing into `<input type="date">` depends on the OS locale, so the page object sets the value with JavaScript and fires the `input` and `change` events.

**What did you find while building the tests?** When I wrote the delete tests I decided that an employee ID must never be reused after a deletion. The first version of the app reused the highest ID, so I changed the app to keep an ID counter. This is an example of tests driving a requirement.

**How would you add parallel execution?** The driver is already stored in a `ThreadLocal` (`DriverHolder`); set `parallel="methods"` and `thread-count` in `testng.xml`.

**What are the limits of this project?** The app has no backend, so there is no API or database testing; I have only executed the suite in Chrome; and the build environment could not run `mvn` itself, so run it once on your own machine before the interview.

## Concepts used (so you can explain each)

`@BeforeMethod` / `@AfterMethod`, `@DataProvider`, groups (smoke, regression, negative), `ITestListener`, `IReporter`, `WebDriverWait` with `ExpectedConditions`, `ThreadLocal`, Maven Surefire with `suiteXmlFiles`, `-D` system properties.

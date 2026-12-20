package com.hrms.automation.listeners;

import com.hrms.automation.config.ConfigReader;
import org.testng.IReporter;
import org.testng.ISuite;
import org.testng.ISuiteResult;
import org.testng.ITestContext;
import org.testng.ITestResult;
import org.testng.xml.XmlSuite;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Writes a self-contained HTML execution report (target/reports/execution-report.html) with failure screenshots. */
public class HtmlSummaryReporter implements IReporter {
    @Override
    public void generateReport(List<XmlSuite> xmlSuites, List<ISuite> suites, String outputDirectory) {
        List<ITestResult> results = new ArrayList<>();
        String suiteName = "";
        for (ISuite suite : suites) {
            suiteName = suite.getName();
            for (ISuiteResult sr : suite.getResults().values()) {
                ITestContext c = sr.getTestContext();
                results.addAll(c.getPassedTests().getAllResults());
                results.addAll(c.getFailedTests().getAllResults());
                results.addAll(c.getSkippedTests().getAllResults());
            }
        }
        results.sort(Comparator.comparing((ITestResult r) -> r.getTestClass().getName()).thenComparingLong(ITestResult::getStartMillis));
        long passed = results.stream().filter(r -> r.getStatus() == ITestResult.SUCCESS).count();
        long failed = results.stream().filter(r -> r.getStatus() == ITestResult.FAILURE).count();
        long skipped = results.size() - passed - failed;
        long start = results.stream().mapToLong(ITestResult::getStartMillis).min().orElse(0);
        long end = results.stream().mapToLong(ITestResult::getEndMillis).max().orElse(0);

        Path dir = Path.of(ConfigReader.get("report.dir"));
        StringBuilder rows = new StringBuilder();
        for (ITestResult r : results) {
            String status = r.getStatus() == ITestResult.SUCCESS ? "PASS" : r.getStatus() == ITestResult.FAILURE ? "FAIL" : "SKIP";
            String desc = r.getMethod().getDescription() == null || r.getMethod().getDescription().isEmpty() ? r.getName() : r.getMethod().getDescription();
            Object[] params = r.getParameters();
            StringBuilder detail = new StringBuilder();
            if (params.length > 0) detail.append("<div class=m>data: ").append(esc(String.join(" | ", java.util.Arrays.stream(params).map(String::valueOf).toList()))).append("</div>");
            if (r.getThrowable() != null) detail.append("<div class=err>").append(esc(String.valueOf(r.getThrowable().getMessage()).split("\n")[0])).append("</div>");
            Object shot = r.getAttribute("screenshot");
            if (shot != null) {
                String rel = dir.toAbsolutePath().relativize(Path.of(shot.toString())).toString().replace('\\', '/');
                detail.append("<a href=\"").append(rel).append("\"><img src=\"").append(rel).append("\" alt=\"failure screenshot\"></a>");
            }
            rows.append("<tr class=").append(status).append("><td>").append(esc(r.getTestClass().getRealClass().getSimpleName()))
                .append("</td><td>").append(esc(desc)).append(detail).append("</td><td><b>").append(status).append("</b></td><td>")
                .append(r.getEndMillis() - r.getStartMillis()).append(" ms</td></tr>\n");
        }
        String html = """
            <!doctype html><html lang="en"><head><meta charset="utf-8"><title>Execution report - %s</title><style>
            body{font:14px/1.5 system-ui,Segoe UI,Arial,sans-serif;margin:32px;color:#0f2a2e;background:#f2f5f1}h1{margin:0 0 4px}
            .cards{display:flex;gap:12px;margin:18px 0}.card{background:#fff;border:1px solid #d6ddd7;border-top:4px solid #0e6b66;padding:10px 18px;min-width:110px}
            .card b{display:block;font-size:26px}.card.f{border-top-color:#b3261e}.card.s{border-top-color:#f2b705}
            table{border-collapse:collapse;width:100%%;background:#fff}th,td{border-bottom:1px solid #d6ddd7;padding:8px 10px;text-align:left;vertical-align:top}th{background:#e9eee9}
            tr.PASS b{color:#1e7b4a}tr.FAIL b{color:#b3261e}tr.FAIL{background:#fff7f6}tr.SKIP b{color:#8a5a00}.m{color:#586764;font-size:12px}.err{color:#b3261e;font-size:13px;margin-top:4px}
            img{display:block;max-width:360px;margin-top:8px;border:1px solid #d6ddd7}</style></head><body>
            <h1>Test execution report</h1><div class=m>%s &middot; browser: %s (headless: %s) &middot; Java %s &middot; run at %s &middot; duration %.1f s</div>
            <div class=cards><div class=card><b>%d</b>Total</div><div class=card><b>%d</b>Passed</div><div class="card f"><b>%d</b>Failed</div><div class="card s"><b>%d</b>Skipped</div></div>
            <table><thead><tr><th>Class</th><th>Test case</th><th>Result</th><th>Time</th></tr></thead><tbody>
            %s</tbody></table></body></html>
            """.formatted(esc(suiteName), esc(suiteName), esc(ConfigReader.get("browser")), ConfigReader.get("headless"), System.getProperty("java.version"),
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")), (end - start) / 1000.0, results.size(), passed, failed, skipped, rows);
        try {
            Files.createDirectories(dir);
            Files.writeString(dir.resolve("execution-report.html"), html);
            System.out.println("Execution report: " + dir.resolve("execution-report.html").toAbsolutePath());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static String esc(String s) { return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;"); }
}

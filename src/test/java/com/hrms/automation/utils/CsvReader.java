package com.hrms.automation.utils;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Minimal CSV reader for data-driven tests (header row skipped, no quoted fields). Supports {FUTURE} and {REPEAT:x:n} placeholders. */
public final class CsvReader {
    private static final Pattern REPEAT = Pattern.compile("\\{REPEAT:(.):(\\d+)}");
    private CsvReader() { }

    public static Object[][] read(String resource) { return read(resource, ","); }

    public static Object[][] read(String resource, String delimiter) {
        List<Object[]> rows = new ArrayList<>();
        try (InputStream in = CsvReader.class.getClassLoader().getResourceAsStream(resource)) {
            if (in == null) throw new IOException("Test data file not found on classpath: " + resource);
            BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            reader.readLine();
            for (String line; (line = reader.readLine()) != null; ) {
                if (line.isBlank() || line.startsWith("#")) continue;
                String[] cells = line.split(java.util.regex.Pattern.quote(delimiter), -1);
                for (int i = 0; i < cells.length; i++) cells[i] = expand(cells[i]);
                rows.add(cells);
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return rows.toArray(new Object[0][]);
    }

    private static String expand(String cell) {
        String value = cell.replace("{FUTURE}", LocalDate.now().plusDays(30).toString());
        Matcher m = REPEAT.matcher(value);
        StringBuilder sb = new StringBuilder();
        while (m.find()) m.appendReplacement(sb, Matcher.quoteReplacement(m.group(1).repeat(Integer.parseInt(m.group(2)))));
        m.appendTail(sb);
        return sb.toString();
    }
}

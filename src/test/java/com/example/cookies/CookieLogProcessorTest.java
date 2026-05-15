package com.example.cookies;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CookieLogProcessorTest {
    private static final String SAMPLE_LOG = String.join(
            System.lineSeparator(),
            "cookie,timestamp",
            "AtY0laUfhglK3lC7,2018-12-09T14:19:00+00:00",
            "SAZuXPGUrfbcn5UA,2018-12-09T10:13:00+00:00",
            "5UAVanZf6UtGyKVS,2018-12-09T07:25:00+00:00",
            "AtY0laUfhglK3lC7,2018-12-09T06:19:00+00:00",
            "SAZuXPGUrfbcn5UA,2018-12-08T22:03:00+00:00",
            "4sMM2LxV07bPJzwf,2018-12-08T21:30:00+00:00",
            "fbcn5UAVanZf6UtG,2018-12-08T09:30:00+00:00",
            "4sMM2LxV07bPJzwf,2018-12-07T23:30:00+00:00",
            "");

    @TempDir
    Path tempDir;

    private final CookieLogProcessor processor = new CookieLogProcessor();

    @Test
    void returnsSingleMostActiveCookie() throws IOException {
        Path cookieLog = writeCookieLog(SAMPLE_LOG);

        assertEquals(List.of("AtY0laUfhglK3lC7"), processor.findMostActiveCookies(cookieLog, "2018-12-09"));
    }

    @Test
    void returnsAllCookiesTiedForMostActive() throws IOException {
        Path cookieLog = writeCookieLog(SAMPLE_LOG);

        assertEquals(
                List.of("SAZuXPGUrfbcn5UA", "4sMM2LxV07bPJzwf", "fbcn5UAVanZf6UtG"),
                processor.findMostActiveCookies(cookieLog, "2018-12-08"));
    }

    @Test
    void returnsEmptyListWhenDateHasNoCookies() throws IOException {
        Path cookieLog = writeCookieLog(SAMPLE_LOG);

        assertEquals(List.of(), processor.findMostActiveCookies(cookieLog, "2018-12-10"));
    }

    @Test
    void onlyCountsMatchingDate() throws IOException {
        Path cookieLog = writeCookieLog(String.join(
                System.lineSeparator(),
                "cookie,timestamp",
                "alpha,2018-12-09T23:00:00+00:00",
                "alpha,2018-12-09T21:00:00+00:00",
                "beta,2018-12-08T23:00:00+00:00",
                "beta,2018-12-08T22:00:00+00:00",
                ""));

        assertEquals(List.of("alpha"), processor.findMostActiveCookies(cookieLog, "2018-12-09"));
    }

    @Test
    void returnsEmptyListForFileWithOnlyHeader() throws IOException {
        Path cookieLog = writeCookieLog("cookie,timestamp" + System.lineSeparator());

        assertEquals(List.of(), processor.findMostActiveCookies(cookieLog, "2018-12-09"));
    }

    private Path writeCookieLog(String content) throws IOException {
        Path cookieLog = tempDir.resolve("cookie_log.csv");
        Files.writeString(cookieLog, content, StandardCharsets.UTF_8);
        return cookieLog;
    }
}

package com.example.cookies;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class MostActiveCookieTest {
    @TempDir
    Path tempDir;

    @Test
    void cliPrintsOneCookiePerLine() throws IOException {
        Path cookieLog = tempDir.resolve("cookie_log.csv");
        Files.writeString(
                cookieLog,
                String.join(
                        System.lineSeparator(),
                        "cookie,timestamp",
                        "alpha,2018-12-09T23:00:00+00:00",
                        "beta,2018-12-09T22:00:00+00:00",
                        "alpha,2018-12-09T21:00:00+00:00",
                        ""),
                StandardCharsets.UTF_8);

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        try {
            System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
            int exitCode = new MostActiveCookie().run(new String[] {cookieLog.toString(), "-d", "2018-12-09"});

            assertEquals(0, exitCode);
            assertEquals("alpha" + System.lineSeparator(), output.toString(StandardCharsets.UTF_8));
        } finally {
            System.setOut(originalOut);
        }
    }
}

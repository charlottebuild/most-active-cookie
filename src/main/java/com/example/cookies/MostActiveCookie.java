package com.example.cookies;

import java.nio.file.Path;
import java.util.List;

public class MostActiveCookie {
    public static void main(String[] args) {
        int exitCode = new MostActiveCookie().run(args);
        System.exit(exitCode);
    }

    int run(String[] args) {
        CommandLineOptions options;
        try {
            options = CommandLineOptions.parse(args);
        } catch (IllegalArgumentException error) {
            System.err.println("Error: " + error.getMessage());
            printUsage();
            return 1;
        }

        try {
            CookieLogProcessor processor = new CookieLogProcessor();
            List<String> winners = processor.findMostActiveCookies(options.cookieLogPath, options.targetDate);
            for (String winner : winners) {
                System.out.println(winner);
            }
            return 0;
        } catch (Exception error) {
            System.err.println("Error: " + error.getMessage());
            return 1;
        }
    }

    private static void printUsage() {
        System.err.println("Usage: ./most_active_cookie cookie_log.csv -d YYYY-MM-DD");
    }

    private static class CommandLineOptions {
        private final Path cookieLogPath;
        private final String targetDate;

        private CommandLineOptions(Path cookieLogPath, String targetDate) {
            this.cookieLogPath = cookieLogPath;
            this.targetDate = targetDate;
        }

        private static CommandLineOptions parse(String[] args) {
            if (args.length != 3) {
                throw new IllegalArgumentException("expected a cookie log path and -d date argument");
            }
            if (!"-d".equals(args[1])) {
                throw new IllegalArgumentException("expected -d before the date argument");
            }
            if (!args[2].matches("\\d{4}-\\d{2}-\\d{2}")) {
                throw new IllegalArgumentException("date must use YYYY-MM-DD format");
            }
            return new CommandLineOptions(Path.of(args[0]), args[2]);
        }
    }
}

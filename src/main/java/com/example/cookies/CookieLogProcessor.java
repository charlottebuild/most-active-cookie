package com.example.cookies;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CookieLogProcessor {
    public List<String> findMostActiveCookies(Path cookieLogPath, String targetDate) throws IOException {
        Map<String, Integer> counts = new LinkedHashMap<>();

        try (BufferedReader reader = Files.newBufferedReader(cookieLogPath, StandardCharsets.UTF_8)) {
            String header = reader.readLine();
            if (header == null) {
                return List.of();
            }

            String line;
            while ((line = reader.readLine()) != null) {
                CookieLogEntry entry = parseLine(line);
                String entryDate = entry.timestampDate();
                if (entryDate.equals(targetDate)) {
                    counts.put(entry.cookie(), counts.getOrDefault(entry.cookie(), 0) + 1);
                }
            }
        }

        return mostActiveCookies(counts);
    }

    private CookieLogEntry parseLine(String line) {
        String[] fields = line.split(",", -1);
        if (fields.length != 2) {
            throw new IllegalArgumentException("Invalid cookie log line: " + line);
        }
        return new CookieLogEntry(fields[0], fields[1]);
    }

    private List<String> mostActiveCookies(Map<String, Integer> counts) {
        if (counts.isEmpty()) {
            return List.of();
        }

        int highestCount = counts.values().stream().mapToInt(Integer::intValue).max().orElse(0);
        List<String> winners = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : counts.entrySet()) {
            if (entry.getValue() == highestCount) {
                winners.add(entry.getKey());
            }
        }
        return winners;
    }

    private static class CookieLogEntry {
        private final String cookie;
        private final String timestamp;

        private CookieLogEntry(String cookie, String timestamp) {
            this.cookie = cookie;
            this.timestamp = timestamp;
        }

        private String cookie() {
            return cookie;
        }

        private String timestampDate() {
            if (timestamp.length() < 10) {
                throw new IllegalArgumentException("Invalid timestamp: " + timestamp);
            }
            return timestamp.substring(0, 10);
        }
    }
}

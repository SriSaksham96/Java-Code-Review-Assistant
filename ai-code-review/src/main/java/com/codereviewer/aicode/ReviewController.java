package com.codereviewer.aicode;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
public class ReviewController {

    @PostMapping("/api/upload")
    public ResponseEntity<Map<String, Object>> upload(
            @RequestParam("file") MultipartFile file,
            @RequestHeader(value = "Origin", required = false) String origin
    ) throws Exception {
        File tempFile = File.createTempFile("upload-", ".java");
        file.transferTo(tempFile);

        Process process = new ProcessBuilder(
                "java",
                "-jar",
                "checkstyle.jar",
                "-c",
                "src/main/resources/google_checks.xml",
                tempFile.getAbsolutePath()
        ).redirectErrorStream(true).start();

        String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        process.waitFor();
        Files.deleteIfExists(tempFile.toPath());

        List<Map<String, Object>> issues = parseIssues(output);

        return ResponseEntity.ok()
                .headers(corsHeaders(origin))
                .body(Map.of(
                "issues", issues,
                "score", calculateScoreFromIssues(issues),
                "suggestions", generateSuggestions(issues)
        ));
    }

    @RequestMapping(value = "/api/upload", method = RequestMethod.OPTIONS)
    public ResponseEntity<Void> uploadOptions(
            @RequestHeader(value = "Origin", required = false) String origin
    ) {
        return ResponseEntity.ok()
                .headers(corsHeaders(origin))
                .build();
    }

    private List<Map<String, Object>> parseIssues(String output) {
        List<Map<String, Object>> issues = new ArrayList<>();

        for (String line : output.split("\\R")) {
            if (line.startsWith("Starting audit") || line.startsWith("Audit done")) {
                continue;
            }

            try {
                String[] parts = line.split(":", 4);
                if (parts.length < 4) {
                    continue;
                }

                String lineNumber = parts[1].trim();

                // ensure it's a valid number
                if (!lineNumber.matches("\\d+")) {
                    continue;
                }

                // detect type
                String type = "Info";
                if (line.contains("[ERROR]")) {
                    type = "Error";
                } else if (line.contains("[WARN]")) {
                    type = "Warning";
                }

                String message = parts[3].trim();

                issues.add(Map.of(
                        "type", type,
                        "line", Integer.parseInt(lineNumber),
                        "message", message
                ));
            } catch (Exception e) {
                e.printStackTrace();
                continue;
            }
        }

        return issues;
    }

    private double calculateScore(String output) {
        double score = 10;

        for (String line : output.split("\\R")) {
            if (line.contains("[ERROR]")) {
                score -= 1;
            } else if (line.contains("[WARN]")) {
                score -= 0.5;
            }
        }

        return Math.max(score, 0);
    }

    private double calculateScoreFromIssues(List<Map<String, Object>> issues) {
        double score = 10;

        for (Map<String, Object> issue : issues) {
            String type = issue.get("type").toString();

            if (type.equals("Error")) {
                score -= 1;
            } else if (type.equals("Warning")) {
                score -= 0.5;
            }
        }

        return Math.max(score, 0);
    }

    private List<String> generateSuggestions(List<Map<String, Object>> issues) {
        Set<String> suggestions = new LinkedHashSet<>();

        for (Map<String, Object> issue : issues) {
            String message = issue.get("message").toString();

            if (message.contains("Javadoc")) {
                suggestions.add("Add comments for better readability");
            }
            if (message.contains("Whitespace")) {
                suggestions.add("Fix spacing around operators");
            }
            if (message.contains("Indentation")) {
                suggestions.add("Fix indentation for consistent formatting");
            }
        }

        return new ArrayList<>(suggestions);
    }

    private HttpHeaders corsHeaders(String origin) {
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, allowedOrigin(origin));
        headers.add(HttpHeaders.ACCESS_CONTROL_ALLOW_METHODS, "POST, OPTIONS");
        headers.add(HttpHeaders.ACCESS_CONTROL_ALLOW_HEADERS, "*");
        headers.add(HttpHeaders.ACCESS_CONTROL_MAX_AGE, "3600");
        return headers;
    }

    private String allowedOrigin(String origin) {
        if ("http://localhost:5500".equals(origin) || "http://127.0.0.1:5500".equals(origin)) {
            return origin;
        }

        return "http://localhost:5500";
    }
}

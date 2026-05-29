package com.example.Autonomous.Incident.Management.Platform.service;

import com.example.Autonomous.Incident.Management.Platform.dto.RootCauseAnalysis;
import com.example.Autonomous.Incident.Management.Platform.model.Alert;
import com.example.Autonomous.Incident.Management.Platform.model.Incident;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class GeminiRCAService {

    private final ChatClient chatClient;

    // Analyze root cause from list of alerts
    public RootCauseAnalysis analyzeRootCause(List<Alert> alerts) {
        log.info("🤖 Calling Gemini API for RCA on {} alerts", alerts.size());

        String alertsSummary = alerts.stream()
                .map(a -> String.format(
                        "- Alert: %s | Service: %s | Severity: %s | Message: %s",
                        a.getAlertName(),
                        a.getServiceName(),
                        a.getSeverity(),
                        a.getMessage()))
                .collect(Collectors.joining("\n"));

        String prompt = """
                You are an expert Site Reliability Engineer (SRE) analyzing
                a production incident. Based on the following firing alerts,
                provide a detailed root cause analysis.
                
                FIRING ALERTS:
                %s
                
                Provide your analysis in the following exact JSON format
                (no markdown, no backticks, pure JSON only):
                {
                  "rootCause": "brief root cause explanation",
                  "confidence": 85,
                  "affectedComponents": ["service1", "service2"],
                  "immediateActions": [
                    "action 1",
                    "action 2",
                    "action 3"
                  ],
                  "estimatedImpact": "impact description",
                  "suggestedSeverity": "CRITICAL",
                  "preventionSteps": [
                    "prevention step 1",
                    "prevention step 2"
                  ]
                }
                """.formatted(alertsSummary);

        try {
            String response = chatClient
                    .prompt(prompt)
                    .call()
                    .content();

            log.info("✅ Gemini RCA response received");
            log.debug("Raw Gemini response: {}", response);

            return parseRCAResponse(response, alerts);

        }  catch (Exception e) {
        log.error("❌ Gemini API call failed: {} | Cause: {}",
                e.getMessage(), e.getCause());
        e.printStackTrace(); // ADD THIS temporarily
        return fallbackRCA(alerts);
    }
    }

    // Analyze a single incident
    public RootCauseAnalysis analyzeIncident(Incident incident,
                                             List<Alert> relatedAlerts) {
        log.info("🤖 Calling Gemini for incident analysis: {}",
                incident.getId());

        String prompt = """
                You are an expert SRE analyzing a production incident.
                
                INCIDENT DETAILS:
                - Title: %s
                - Severity: %s
                - Service: %s
                - Description: %s
                
                RELATED ALERTS:
                %s
                
                Provide root cause analysis in this exact JSON format
                (no markdown, no backticks, pure JSON only):
                {
                  "rootCause": "detailed root cause",
                  "confidence": 90,
                  "affectedComponents": ["component1"],
                  "immediateActions": ["action1", "action2"],
                  "estimatedImpact": "impact on users and business",
                  "suggestedSeverity": "CRITICAL",
                  "preventionSteps": ["step1", "step2"],
                  "estimatedResolutionMinutes": 30
                }
                """.formatted(
                incident.getTitle(),
                incident.getSeverity(),
                incident.getServiceName(),
                incident.getDescription(),
                relatedAlerts.stream()
                        .map(a -> "- " + a.getAlertName()
                                + " | " + a.getServiceName())
                        .collect(Collectors.joining("\n")));

        try {
            String response = chatClient
                    .prompt(prompt)
                    .call()
                    .content();

            log.info("✅ Gemini incident analysis complete");
            return parseRCAResponse(response, relatedAlerts);

        } catch (Exception e) {
            log.error("❌ Gemini API call failed: {}", e.getMessage());
            return fallbackRCA(relatedAlerts);
        }
    }

    // Generate automated runbook suggestion
    public String generateRunbook(Incident incident) {
        log.info("🤖 Generating runbook for incident: {}", incident.getId());

        String prompt = """
                You are an expert SRE. Generate a step-by-step runbook
                for resolving this incident.
                
                INCIDENT:
                - Title: %s
                - Severity: %s
                - Service: %s
                - Description: %s
                
                Generate a clear, actionable runbook with:
                1. Immediate triage steps
                2. Investigation commands
                3. Resolution steps
                4. Verification steps
                5. Rollback plan
                
                Keep it concise and practical for an on-call engineer.
                """.formatted(
                incident.getTitle(),
                incident.getSeverity(),
                incident.getServiceName(),
                incident.getDescription());

        try {
            return chatClient.prompt(prompt).call().content();
        } catch (Exception e) {
            log.error("❌ Runbook generation failed: {}", e.getMessage());
            return "Runbook generation unavailable. Please investigate manually.";
        }
    }

    private RootCauseAnalysis parseRCAResponse(String response,
                                               List<Alert> alerts) {
        try {
            // Clean response — remove any markdown if present
            String cleaned = response
                    .replace("```json", "")
                    .replace("```", "")
                    .trim();

            // Basic JSON parsing for key fields
            String rootCause = extractJsonField(cleaned, "rootCause");
            String impact = extractJsonField(cleaned, "estimatedImpact");
            String severityStr = extractJsonField(cleaned, "suggestedSeverity");

            Incident.Severity severity = Incident.Severity.HIGH;
            try {
                if (severityStr != null) {
                    severity = Incident.Severity.valueOf(
                            severityStr.toUpperCase());
                }
            } catch (Exception ignored) {}

            return RootCauseAnalysis.builder()
                    .rootCause(rootCause != null ? rootCause
                            : "Unable to determine root cause")
                    .estimatedImpact(impact != null ? impact
                            : "Impact assessment unavailable")
                    .suggestedSeverity(severity)
                    .confidence(extractIntField(cleaned, "confidence"))
                    .rawAnalysis(cleaned)
                    .aiGenerated(true)
                    .build();

        } catch (Exception e) {
            log.error("Failed to parse Gemini response: {}", e.getMessage());
            return fallbackRCA(alerts);
        }
    }

    private String extractJsonField(String json, String field) {
        try {
            String search = "\"" + field + "\"";
            int idx = json.indexOf(search);
            if (idx == -1) return null;
            int colonIdx = json.indexOf(":", idx);
            int startIdx = json.indexOf("\"", colonIdx) + 1;
            int endIdx = json.indexOf("\"", startIdx);
            return json.substring(startIdx, endIdx);
        } catch (Exception e) {
            return null;
        }
    }

    private int extractIntField(String json, String field) {
        try {
            String search = "\"" + field + "\"";
            int idx = json.indexOf(search);
            if (idx == -1) return 75;
            int colonIdx = json.indexOf(":", idx) + 1;
            StringBuilder num = new StringBuilder();
            for (int i = colonIdx; i < json.length(); i++) {
                char c = json.charAt(i);
                if (Character.isDigit(c)) num.append(c);
                else if (num.length() > 0) break;
            }
            return num.length() > 0 ? Integer.parseInt(num.toString()) : 75;
        } catch (Exception e) {
            return 75;
        }
    }

    private RootCauseAnalysis fallbackRCA(List<Alert> alerts) {
        String services = alerts.stream()
                .map(Alert::getServiceName)
                .filter(s -> s != null)
                .distinct()
                .collect(Collectors.joining(", "));

        return RootCauseAnalysis.builder()
                .rootCause("AI analysis unavailable. Manual investigation required for: "
                        + services)
                .estimatedImpact("Unknown — please investigate")
                .suggestedSeverity(Incident.Severity.HIGH)
                .confidence(0)
                .aiGenerated(false)
                .rawAnalysis("Fallback — Gemini API unavailable")
                .build();
    }
}
package com.example.Autonomous.Incident.Management.Platform.service;

import com.example.Autonomous.Incident.Management.Platform.dto.SlackNotificationRequest;
import com.example.Autonomous.Incident.Management.Platform.model.Incident;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;

@Service
@Slf4j
public class NotificationService {

    @Value("${notification.slack.webhook-url}")
    private String slackWebhookUrl;

    @Value("${notification.slack.enabled:true}")
    private boolean slackEnabled;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    public void sendIncidentCreatedNotification(Incident incident) {
        if (!slackEnabled) {
            log.info("Slack notifications disabled — skipping");
            return;
        }

        log.info("📨 Sending Slack notification for new incident: {}",
                incident.getId());

        String severityEmoji = getSeverityEmoji(incident.getSeverity());

        SlackNotificationRequest request = SlackNotificationRequest.builder()
                .blocks(List.of(
                        // Header
                        SlackNotificationRequest.SlackBlock.builder()
                                .type("header")
                                .text(SlackNotificationRequest.SlackText.builder()
                                        .type("plain_text")
                                        .text(severityEmoji + " NEW INCIDENT: "
                                                + incident.getTitle())
                                        .build())
                                .build(),
                        // Details
                        SlackNotificationRequest.SlackBlock.builder()
                                .type("section")
                                .fields(List.of(
                                        SlackNotificationRequest.SlackField.builder()
                                                .type("mrkdwn")
                                                .text("*Severity:*\n" + incident.getSeverity())
                                                .build(),
                                        SlackNotificationRequest.SlackField.builder()
                                                .type("mrkdwn")
                                                .text("*Status:*\n" + incident.getStatus())
                                                .build(),
                                        SlackNotificationRequest.SlackField.builder()
                                                .type("mrkdwn")
                                                .text("*Service:*\n" + incident.getServiceName())
                                                .build(),
                                        SlackNotificationRequest.SlackField.builder()
                                                .type("mrkdwn")
                                                .text("*Source:*\n" + incident.getSource())
                                                .build()
                                ))
                                .build(),
                        // Description
                        SlackNotificationRequest.SlackBlock.builder()
                                .type("section")
                                .text(SlackNotificationRequest.SlackText.builder()
                                        .type("mrkdwn")
                                        .text("*Description:*\n"
                                                + (incident.getDescription() != null
                                                ? incident.getDescription()
                                                : "No description provided"))
                                        .build())
                                .build(),
                        // Incident ID
                        SlackNotificationRequest.SlackBlock.builder()
                                .type("context")
                                .text(SlackNotificationRequest.SlackText.builder()
                                        .type("mrkdwn")
                                        .text("🔖 Incident ID: `" + incident.getId() + "`")
                                        .build())
                                .build()
                ))
                .build();

        sendToSlack(request);
    }

    public void sendIncidentResolvedNotification(Incident incident) {
        if (!slackEnabled) return;

        log.info("📨 Sending Slack resolved notification for: {}",
                incident.getId());

        SlackNotificationRequest request = SlackNotificationRequest.builder()
                .blocks(List.of(
                        SlackNotificationRequest.SlackBlock.builder()
                                .type("header")
                                .text(SlackNotificationRequest.SlackText.builder()
                                        .type("plain_text")
                                        .text("✅ RESOLVED: " + incident.getTitle())
                                        .build())
                                .build(),
                        SlackNotificationRequest.SlackBlock.builder()
                                .type("section")
                                .fields(List.of(
                                        SlackNotificationRequest.SlackField.builder()
                                                .type("mrkdwn")
                                                .text("*Service:*\n" + incident.getServiceName())
                                                .build(),
                                        SlackNotificationRequest.SlackField.builder()
                                                .type("mrkdwn")
                                                .text("*Resolved At:*\n"
                                                        + incident.getResolvedAt())
                                                .build()
                                ))
                                .build()
                ))
                .build();

        sendToSlack(request);
    }

    public void sendCriticalEscalationNotification(Incident incident) {
        if (!slackEnabled) return;

        log.warn("🚨 Sending CRITICAL escalation notification: {}",
                incident.getId());

        SlackNotificationRequest request = SlackNotificationRequest.builder()
                .text("🚨 @channel CRITICAL INCIDENT UNACKNOWLEDGED!")
                .blocks(List.of(
                        SlackNotificationRequest.SlackBlock.builder()
                                .type("header")
                                .text(SlackNotificationRequest.SlackText.builder()
                                        .type("plain_text")
                                        .text("🚨 ESCALATION: " + incident.getTitle())
                                        .build())
                                .build(),
                        SlackNotificationRequest.SlackBlock.builder()
                                .type("section")
                                .text(SlackNotificationRequest.SlackText.builder()
                                        .type("mrkdwn")
                                        .text("*This CRITICAL incident has been unacknowledged"
                                                + " for 10+ minutes!*\n"
                                                + "Service: " + incident.getServiceName()
                                                + " | ID: `" + incident.getId() + "`")
                                        .build())
                                .build()
                ))
                .build();

        sendToSlack(request);
    }

    private void sendToSlack(SlackNotificationRequest request) {
        try {
            String jsonBody = objectMapper.writeValueAsString(request);

            HttpRequest httpRequest = HttpRequest.newBuilder()
                    .uri(URI.create(slackWebhookUrl))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .timeout(Duration.ofSeconds(10))
                    .build();

            HttpResponse<String> response = httpClient.send(
                    httpRequest,
                    HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                log.info("✅ Slack notification sent successfully");
            } else {
                log.error("❌ Slack notification failed: {} — {}",
                        response.statusCode(), response.body());
            }

        } catch (Exception e) {
            log.error("❌ Failed to send Slack notification: {}",
                    e.getMessage());
        }
    }

    private String getSeverityEmoji(Incident.Severity severity) {
        return switch (severity) {
            case CRITICAL -> "🔴";
            case HIGH -> "🟠";
            case MEDIUM -> "🟡";
            case LOW -> "🟢";
        };
    }
}
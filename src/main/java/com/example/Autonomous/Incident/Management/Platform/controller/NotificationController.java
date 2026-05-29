package com.example.Autonomous.Incident.Management.Platform.controller;

import com.example.Autonomous.Incident.Management.Platform.model.Incident;
import com.example.Autonomous.Incident.Management.Platform.repository.IncidentRepository;
import com.example.Autonomous.Incident.Management.Platform.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;
    private final IncidentRepository incidentRepository;

    @PostMapping("/test")
    public ResponseEntity<String> testSlack() {
        Incident testIncident = Incident.builder()
                .id(UUID.randomUUID())
                .title("Test Notification")
                .severity(Incident.Severity.HIGH)
                .status(Incident.Status.OPEN)
                .serviceName("test-service")
                .source("Manual Test")
                .build();

        notificationService.sendIncidentCreatedNotification(testIncident);
        return ResponseEntity.ok("Test notification sent to Slack!");
    }

    @PostMapping("/incident/{id}")
    public ResponseEntity<String> notifyIncident(@PathVariable UUID id) {
        Incident incident = incidentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Incident not found: " + id));
        notificationService.sendIncidentCreatedNotification(incident);
        return ResponseEntity.ok("Notification sent for incident: " + id);
    }
}
package com.example.Autonomous.Incident.Management.Platform.service;

import com.example.Autonomous.Incident.Management.Platform.dto.IncidentEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class IncidentEventConsumer {

    @KafkaListener(
            topics = "incident-created",
            groupId = "incident-service-group",
            containerFactory = "incidentKafkaListenerContainerFactory"
    )
    public void consumeIncidentCreated(IncidentEvent event) {
        System.out.println("\n========================================");
        System.out.println("📥 INCIDENT CREATED EVENT RECEIVED");
        System.out.println("ID       : " + event.getIncidentId());
        System.out.println("Title    : " + event.getTitle());
        System.out.println("Severity : " + event.getSeverity());
        System.out.println("Service  : " + event.getServiceName());
        System.out.println("Time     : " + event.getOccurredAt());
        System.out.println("========================================\n");

        log.info("Incident event processed successfully: {}", event.getIncidentId());
    }

    @KafkaListener(
            topics = "incident-updated",
            groupId = "incident-service-group",
            containerFactory = "incidentKafkaListenerContainerFactory"
    )
    public void consumeIncidentUpdated(IncidentEvent event) {
        log.info("📥 INCIDENT UPDATED → ID: {} | Status: {} | Severity: {}",
                event.getIncidentId(), event.getStatus(), event.getSeverity());
    }

    @KafkaListener(
            topics = "incident-resolved",
            groupId = "incident-service-group",
            containerFactory = "incidentKafkaListenerContainerFactory"
    )
    public void consumeIncidentResolved(IncidentEvent event) {
        log.info("✅ INCIDENT RESOLVED → ID: {} | Service: {} | Time: {}",
                event.getIncidentId(), event.getServiceName(), event.getOccurredAt());
    }
}

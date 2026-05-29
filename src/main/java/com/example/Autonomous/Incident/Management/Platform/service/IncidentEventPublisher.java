package com.example.Autonomous.Incident.Management.Platform.service;

import com.example.Autonomous.Incident.Management.Platform.config.KafkaTopicConfig;
import com.example.Autonomous.Incident.Management.Platform.dto.IncidentEvent;
import com.example.Autonomous.Incident.Management.Platform.model.Incident;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Slf4j
public class IncidentEventPublisher {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void publishIncidentCreated(Incident incident) {
        IncidentEvent event = buildEvent(incident, IncidentEvent.EventType.INCIDENT_CREATED);
        sendEvent(KafkaTopicConfig.INCIDENT_CREATED_TOPIC,
                incident.getId().toString(), event);
    }

    public void publishIncidentUpdated(Incident incident) {
        IncidentEvent event = buildEvent(incident, IncidentEvent.EventType.INCIDENT_UPDATED);
        sendEvent(KafkaTopicConfig.INCIDENT_UPDATED_TOPIC,
                incident.getId().toString(), event);
    }

    public void publishIncidentResolved(Incident incident) {
        IncidentEvent event = buildEvent(incident, IncidentEvent.EventType.INCIDENT_RESOLVED);
        sendEvent(KafkaTopicConfig.INCIDENT_RESOLVED_TOPIC,
                incident.getId().toString(), event);
    }

    private void sendEvent(String topic, String key, IncidentEvent event) {
        CompletableFuture<SendResult<String, Object>> future =
                kafkaTemplate.send(topic, key, event);

        future.whenComplete((result, ex) -> {
            if (ex == null) {
                log.info("Event published to topic [{}] partition [{}] offset [{}] → {}",
                        topic,
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset(),
                        event.getEventType());
            } else {
                log.error("Failed to publish event to topic [{}]: {}",
                        topic, ex.getMessage(), ex);
            }
        });
    }

    private IncidentEvent buildEvent(Incident incident, IncidentEvent.EventType eventType) {
        return IncidentEvent.builder()
                .incidentId(incident.getId())
                .title(incident.getTitle())
                .severity(incident.getSeverity())
                .status(incident.getStatus())
                .serviceName(incident.getServiceName())
                .source(incident.getSource())
                .assignedTo(incident.getAssignedTo())
                .eventType(eventType)
                .occurredAt(LocalDateTime.now())
                .build();
    }
}
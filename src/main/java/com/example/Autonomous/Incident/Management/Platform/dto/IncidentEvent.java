package com.example.Autonomous.Incident.Management.Platform.dto;

import com.example.Autonomous.Incident.Management.Platform.model.Incident;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IncidentEvent {

    private UUID incidentId;
    private String title;
    private Incident.Severity severity;
    private Incident.Status status;
    private String serviceName;
    private String source;
    private String assignedTo;
    private EventType eventType;
    private LocalDateTime occurredAt;

    public enum EventType {
        INCIDENT_CREATED,
        INCIDENT_UPDATED,
        INCIDENT_ACKNOWLEDGED,
        INCIDENT_RESOLVED,
        INCIDENT_CLOSED
    }
}
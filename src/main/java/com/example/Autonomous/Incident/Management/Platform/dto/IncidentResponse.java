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
public class IncidentResponse {

    private UUID id;
    private String title;
    private String description;
    private Incident.Severity severity;
    private Incident.Status status;
    private String source;
    private String serviceName;
    private String assignedTo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime resolvedAt;
}

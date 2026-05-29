package com.example.Autonomous.Incident.Management.Platform.dto;

import com.example.Autonomous.Incident.Management.Platform.model.Alert;
import com.example.Autonomous.Incident.Management.Platform.model.Incident;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AlertResponse {

    private UUID id;
    private String alertName;
    private String source;
    private String serviceName;
    private String environment;
    private String message;
    private Incident.Severity severity;
    private Alert.AlertStatus status;
    private String fingerprint;
    private UUID incidentId;
    private LocalDateTime receivedAt;
    private LocalDateTime resolvedAt;
    private boolean deduplicated;
}
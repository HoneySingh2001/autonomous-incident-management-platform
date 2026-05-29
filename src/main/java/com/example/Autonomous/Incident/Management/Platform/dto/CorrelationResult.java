package com.example.Autonomous.Incident.Management.Platform.dto;

import com.example.Autonomous.Incident.Management.Platform.model.Incident;
import lombok.*;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CorrelationResult {

    private boolean correlated;
    private UUID parentIncidentId;
    private String correlationReason;
    private double correlationScore;
    private Incident.Severity suggestedSeverity;
    private String suggestedTitle;
    private List<UUID> relatedAlertIds;
    private List<String> affectedServices;
    private String rootCauseHint;
}

package com.example.Autonomous.Incident.Management.Platform.dto;

import com.example.Autonomous.Incident.Management.Platform.model.Incident;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RootCauseAnalysis {

    private String rootCause;
    private int confidence;
    private String estimatedImpact;
    private Incident.Severity suggestedSeverity;
    private String rawAnalysis;
    private boolean aiGenerated;
    private LocalDateTime analyzedAt;
}
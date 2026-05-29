package com.example.Autonomous.Incident.Management.Platform.dto;

import com.example.Autonomous.Incident.Management.Platform.model.Incident;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IncidentRequest {

    @NotBlank(message = "Title is required")
    private String title;

    private String description;

    @NotNull(message = "Severity is required")
    private Incident.Severity severity;

    private String source;

    private String serviceName;

    private String assignedTo;
}
package com.example.Autonomous.Incident.Management.Platform.dto;

import com.example.Autonomous.Incident.Management.Platform.model.Incident;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AlertRequest {

    @NotBlank(message = "Alert name is required")
    private String alertName;

    @NotBlank(message = "Source is required")
    private String source;

    private String serviceName;

    private String environment;

    private String message;

    @NotNull(message = "Severity is required")
    private Incident.Severity severity;

    // Extra metadata from monitoring tools
    private Map<String, String> labels;
}
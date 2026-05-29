package com.example.Autonomous.Incident.Management.Platform.controller;

import com.example.Autonomous.Incident.Management.Platform.dto.IncidentRequest;
import com.example.Autonomous.Incident.Management.Platform.dto.IncidentResponse;
import com.example.Autonomous.Incident.Management.Platform.model.Incident;
import com.example.Autonomous.Incident.Management.Platform.service.IncidentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/incidents")
@RequiredArgsConstructor
@Tag(name = "Incidents", description = "Incident lifecycle management APIs")
public class IncidentController {

    private final IncidentService incidentService;

    @PostMapping
    @Operation(
            summary = "Create a new incident",
            description = "Creates a new incident and publishes event to Kafka"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Incident created"),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<IncidentResponse> createIncident(
            @Valid @RequestBody IncidentRequest request) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(incidentService.createIncident(request));
    }

    @GetMapping
    @Operation(summary = "Get all incidents")
    public ResponseEntity<List<IncidentResponse>> getAllIncidents() {
        return ResponseEntity.ok(incidentService.getAllIncidents());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get incident by ID")
    public ResponseEntity<IncidentResponse> getIncidentById(
            @Parameter(description = "Incident UUID")
            @PathVariable UUID id) {
        return ResponseEntity.ok(incidentService.getIncidentById(id));
    }

    @PatchMapping("/{id}/status")
    @Operation(
            summary = "Update incident status",
            description = "Updates status — triggers Slack notification on RESOLVED"
    )
    public ResponseEntity<IncidentResponse> updateStatus(
            @PathVariable UUID id,
            @Parameter(description = "New status value")
            @RequestParam Incident.Status status) {
        return ResponseEntity.ok(incidentService.updateStatus(id, status));
    }

    @GetMapping("/active")
    @Operation(summary = "Get all active incidents")
    public ResponseEntity<List<IncidentResponse>> getActiveIncidents() {
        return ResponseEntity.ok(incidentService.getActiveIncidents());
    }
}
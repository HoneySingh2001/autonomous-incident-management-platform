package com.example.Autonomous.Incident.Management.Platform.service;

import com.example.Autonomous.Incident.Management.Platform.dto.IncidentRequest;
import com.example.Autonomous.Incident.Management.Platform.dto.IncidentResponse;
import com.example.Autonomous.Incident.Management.Platform.exception.IncidentNotFoundException;
import com.example.Autonomous.Incident.Management.Platform.model.Incident;
import com.example.Autonomous.Incident.Management.Platform.repository.IncidentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class IncidentService {

    private final IncidentRepository incidentRepository;
    private final IncidentEventPublisher eventPublisher;
    private final NotificationService notificationService;  // ADD THIS

    @Transactional
    public IncidentResponse createIncident(IncidentRequest request) {
        log.info("Creating incident: {}", request.getTitle());

        Incident incident = Incident.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .severity(request.getSeverity())
                .status(Incident.Status.OPEN)
                .source(request.getSource())
                .serviceName(request.getServiceName())
                .assignedTo(request.getAssignedTo())
                .build();

        Incident saved = incidentRepository.save(incident);
        // Publish event to Kafka
        eventPublisher.publishIncidentCreated(saved);  // ADD THIS
        // Send Slack notification          ← ADD THIS
        notificationService.sendIncidentCreatedNotification(saved);
        log.info("Incident created with ID: {}", saved.getId());
        return mapToResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<IncidentResponse> getAllIncidents() {
        return incidentRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public IncidentResponse getIncidentById(UUID id) {
        Incident incident = incidentRepository.findById(id)
                // With this
                .orElseThrow(() -> new IncidentNotFoundException(id));
        return mapToResponse(incident);
    }

    @Transactional
    public IncidentResponse updateStatus(UUID id, Incident.Status newStatus) {
        Incident incident = incidentRepository.findById(id)
                // With this
                .orElseThrow(() -> new IncidentNotFoundException(id));

        incident.setStatus(newStatus);

        if (newStatus == Incident.Status.RESOLVED) {
            incident.setResolvedAt(LocalDateTime.now());
            eventPublisher.publishIncidentResolved(incident);  // ADD THIS
            notificationService.sendIncidentResolvedNotification(incident); // ADD
        }else {
            eventPublisher.publishIncidentUpdated(incident);   // ADD THIS
        }

        return mapToResponse(incidentRepository.save(incident));
    }

    @Transactional(readOnly = true)
    public List<IncidentResponse> getActiveIncidents() {
        return incidentRepository.findAllActiveIncidents()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private IncidentResponse mapToResponse(Incident incident) {
        return IncidentResponse.builder()
                .id(incident.getId())
                .title(incident.getTitle())
                .description(incident.getDescription())
                .severity(incident.getSeverity())
                .status(incident.getStatus())
                .source(incident.getSource())
                .serviceName(incident.getServiceName())
                .assignedTo(incident.getAssignedTo())
                .createdAt(incident.getCreatedAt())
                .updatedAt(incident.getUpdatedAt())
                .resolvedAt(incident.getResolvedAt())
                .build();
    }
}

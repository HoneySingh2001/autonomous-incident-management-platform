package com.example.Autonomous.Incident.Management.Platform.exception;

import java.util.UUID;

public class IncidentNotFoundException extends RuntimeException {

    public IncidentNotFoundException(UUID id) {
        super("Incident not found with id: " + id);
    }

    public IncidentNotFoundException(String message) {
        super(message);
    }
}
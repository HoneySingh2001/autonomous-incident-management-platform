package com.example.Autonomous.Incident.Management.Platform.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "alerts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Alert {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "alert_name", nullable = false)
    private String alertName;

    @Column(name = "source", nullable = false)
    private String source;

    @Column(name = "service_name")
    private String serviceName;

    @Column(name = "environment")
    private String environment;

    @Column(name = "message", columnDefinition = "TEXT")
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(name = "severity", nullable = false)
    private Incident.Severity severity;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private AlertStatus status;

    @Column(name = "fingerprint", unique = true)
    private String fingerprint;

    @Column(name = "incident_id")
    private UUID incidentId;

    @Column(name = "labels", columnDefinition = "TEXT")
    private String labels;

    @CreationTimestamp
    @Column(name = "received_at", updatable = false)
    private LocalDateTime receivedAt;

    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;

    public enum AlertStatus {
        FIRING, ACKNOWLEDGED, RESOLVED, SUPPRESSED
    }
}
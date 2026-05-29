package com.example.Autonomous.Incident.Management.Platform.repository;

import com.example.Autonomous.Incident.Management.Platform.model.Alert;
import com.example.Autonomous.Incident.Management.Platform.model.Incident;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AlertRepository extends JpaRepository<Alert, UUID> {

    Optional<Alert> findByFingerprint(String fingerprint);

    List<Alert> findByStatus(Alert.AlertStatus status);

    List<Alert> findByServiceName(String serviceName);

    List<Alert> findBySeverity(Incident.Severity severity);

    boolean existsByFingerprintAndStatus(String fingerprint, Alert.AlertStatus status);
}
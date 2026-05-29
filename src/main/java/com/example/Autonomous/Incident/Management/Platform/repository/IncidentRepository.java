package com.example.Autonomous.Incident.Management.Platform.repository;

import com.example.Autonomous.Incident.Management.Platform.model.Incident;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface IncidentRepository extends JpaRepository<Incident, UUID> {

    List<Incident> findByStatus(Incident.Status status);

    List<Incident> findBySeverity(Incident.Severity severity);

    List<Incident> findByServiceName(String serviceName);

    List<Incident> findByAssignedTo(String assignedTo);

    @Query("SELECT i FROM Incident i WHERE i.status != 'CLOSED' ORDER BY i.createdAt DESC")
    List<Incident> findAllActiveIncidents();
}

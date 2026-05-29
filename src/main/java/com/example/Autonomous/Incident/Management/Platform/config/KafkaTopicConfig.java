package com.example.Autonomous.Incident.Management.Platform.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    public static final String INCIDENT_CREATED_TOPIC = "incident-created";
    public static final String INCIDENT_UPDATED_TOPIC = "incident-updated";
    public static final String INCIDENT_RESOLVED_TOPIC = "incident-resolved";
    public static final String NOTIFICATION_TOPIC = "notifications";

    @Bean
    public NewTopic incidentCreatedTopic() {
        return TopicBuilder.name(INCIDENT_CREATED_TOPIC)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic incidentUpdatedTopic() {
        return TopicBuilder.name(INCIDENT_UPDATED_TOPIC)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic incidentResolvedTopic() {
        return TopicBuilder.name(INCIDENT_RESOLVED_TOPIC)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic notificationTopic() {
        return TopicBuilder.name(NOTIFICATION_TOPIC)
                .partitions(3)
                .replicas(1)
                .build();
    }
}

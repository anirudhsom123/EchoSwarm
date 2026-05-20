package com.agent.SeedIngestor.Model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "interaction_logs")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class InteractionLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String simulationTopic;
    private String agentName;
    private String agentRole;

    @Column(columnDefinition = "TEXT")
    private String message;

    private LocalDateTime timestamp;

    public InteractionLog(String simulationTopic, String agentName, String agentRole, String message) {
        this.simulationTopic = simulationTopic;
        this.agentName = agentName;
        this.agentRole = agentRole;
        this.message = message;
        this.timestamp = LocalDateTime.now();
    }

    // Default constructor, getters, and setters omitted for brevity
}

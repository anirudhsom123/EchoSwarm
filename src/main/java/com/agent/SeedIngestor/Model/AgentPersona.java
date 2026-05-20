package com.agent.SeedIngestor.Model;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;
import java.util.UUID;

@RedisHash("AgentPersona") // Stores in Redis under the "AgentPersona" keyspace
@Getter
@Setter
public class AgentPersona {

    @Id
    private String id;
    private String name;
    private String role;           // e.g., "Small Business Owner"
    private String coreBelief;     // e.g., "Taxes suffocate innovation"
    private String systemPrompt;   // The customized prompt this agent will use in debates

    public AgentPersona(String name, String role, String coreBelief, String systemPrompt) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.role = role;
        this.coreBelief = coreBelief;
        this.systemPrompt = systemPrompt;
    }

//    public String getName() {
//        return name;
//    }
//
//    public String getRole() {
//        return role;
//    }

    // Getters and Setters omitted for brevity
}

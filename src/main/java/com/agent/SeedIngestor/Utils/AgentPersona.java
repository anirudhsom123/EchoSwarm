package com.agent.SeedIngestor.Utils;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AgentPersona {
    private String name;
    private String role;
    private String coreBelief;
    private String systemPrompt;

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getCoreBelief() {
        return coreBelief;
    }

    public void setCoreBelief(String coreBelief) {
        this.coreBelief = coreBelief;
    }

    public String getSystemPrompt() {
        return systemPrompt;
    }

    public void setSystemPrompt(String systemPrompt) {
        this.systemPrompt = systemPrompt;
    }

    // 1. THIS IS REQUIRED FOR JACKSON TO WORK!
    public AgentPersona() {
    }

    // 2. Your regular constructor
    public AgentPersona(String name, String role, String coreBelief, String systemPrompt) {
        this.name = name;
        this.role = role;
        this.coreBelief = coreBelief;
        this.systemPrompt = systemPrompt;
    }

    // 3. GETTERS AND SETTERS ARE REQUIRED!
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    // ... (ensure you have getters/setters for role, coreBelief, and systemPrompt too)
}

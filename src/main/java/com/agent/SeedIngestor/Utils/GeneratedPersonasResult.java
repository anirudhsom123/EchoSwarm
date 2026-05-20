package com.agent.SeedIngestor.Utils;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record GeneratedPersonasResult(
        @JsonProperty("personas")
        List<PersonaProfile> personas
) {
    public record PersonaProfile(
            @JsonProperty("name")
            String name,

            @JsonProperty("role")
            String role,

            @JsonProperty("coreBelief")
            String coreBelief,

            @JsonProperty("systemPrompt")
            String systemPrompt
    ) {}
}

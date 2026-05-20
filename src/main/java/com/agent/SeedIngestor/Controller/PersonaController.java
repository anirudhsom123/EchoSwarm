package com.agent.SeedIngestor.Controller;

import com.agent.SeedIngestor.Service.PersonaFactoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api/v1/personas")
public class PersonaController {

    @Autowired
    private PersonaFactoryService personaFactoryService;

    @PostMapping("/generate")
    public ResponseEntity<String> generatePersonas(@RequestBody Map<String, Object> payload) {

        // 1. Extract the topic safely
        String topicId = (String) payload.get("topicId");

        if (topicId == null || topicId.trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Error: 'topicId' is required.");
        }

        // 2. Extract the integer safely (The fix for your crash!)
        // We use the 'Integer' object wrapper instead of the primitive 'int' just in case it is null
        Integer agentCount = 5; // Default to 5 if nothing is provided

        if (payload.get("agentCount") != null) {
            // Because JSON payloads can sometimes parse numbers as Strings, we cast it safely
            agentCount = Integer.parseInt(payload.get("agentCount").toString());
        }

        try {
            // 3. Pass the safe variables to your service
            personaFactoryService.generateSwarm(topicId, agentCount);

            return ResponseEntity.ok("Successfully generated and saved personas to Redis!");

        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Generation failed: " + e.getMessage());
        }
    }

    @GetMapping
    public Object getAllPersona() {
        return personaFactoryService.getAllActiveAgents();
    }
}

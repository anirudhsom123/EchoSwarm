package com.agent.SeedIngestor.Controller;


import com.agent.SeedIngestor.Model.InteractionLog;
import com.agent.SeedIngestor.Repository.InteractionLogRepository;
import com.agent.SeedIngestor.Service.AgentDebateService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin(origins = "*") // Critical for frontend communication
@RequestMapping("/api/v1/arena")
public class ArenaController {

    private final AgentDebateService debateService;
    private final InteractionLogRepository logRepository;

    public ArenaController(AgentDebateService debateService, InteractionLogRepository logRepository) {
        this.debateService = debateService;
        this.logRepository = logRepository;
    }

    @PostMapping("/start")
    public ResponseEntity<String> startSimulation(@RequestBody Map<String, String> payload) {
        String topicId = payload.get("topicId");

        if (topicId == null || topicId.trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Error: 'topicId' is required.");
        }

        // --- THE VIRTUAL THREAD FIX ---
        // This spins up a lightweight background thread to run the LLM debate.
        // It allows this method to instantly return the "200 OK" to the frontend.
        Thread.ofVirtual().start(() -> {
            try {
                debateService.startDebate(topicId);
            } catch (Exception e) {
                System.err.println("Debate crashed in background: " + e.getMessage());
            }
        });

        // The frontend receives this instantly and triggers the 2-second polling!
        return ResponseEntity.ok("Arena Simulation started asynchronously!");
    }

    @GetMapping("/logs/{topicId}")
    public ResponseEntity<List<InteractionLog>> getLogs(@PathVariable String topicId) {
        List<InteractionLog> logs = logRepository.findBySimulationTopicOrderByTimestampAsc(topicId);
        return ResponseEntity.ok(logs);
    }
}
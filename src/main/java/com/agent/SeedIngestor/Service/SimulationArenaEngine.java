package com.agent.SeedIngestor.Service;

import com.agent.SeedIngestor.Model.AgentPersona;
import com.agent.SeedIngestor.Repository.AgentPersonaRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
public class SimulationArenaEngine {

    private final AgentPersonaRepository redisRepository; // From Phase 2
    private final AgentDebateService debateService;

    public SimulationArenaEngine(AgentPersonaRepository redisRepository, AgentDebateService debateService) {
        this.redisRepository = redisRepository;
        this.debateService = debateService;
    }

    public void runDebateRound(String topic) {
        System.out.println("--- Starting Debate Round for: " + topic + " ---");

        // 1. Fetch all active agents from Redis (Lightning fast)
        List<AgentPersona> activeAgents = (List<AgentPersona>) redisRepository.findAll();

        if (activeAgents.isEmpty()) {
            throw new IllegalStateException("No agents found in Redis. Run Phase 2 first!");
        }

        // 2. Utilize Java 21 Virtual Threads for massive concurrency
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {

            // Create a task for each agent
            List<Callable<Void>> tasks = activeAgents.stream()
                    .map(agent -> (Callable<Void>) () -> {
                        // Each agent processes its turn concurrently
                        debateService.startDebate(topic);
                        return null;
                    })
                    .toList();

            // 3. Execute all agents simultaneously.
            // The executor blocks until all virtual threads complete their API calls.
            executor.invokeAll(tasks);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Simulation round was interrupted.");
        }

        System.out.println("--- Round Complete ---");
    }
}

package com.agent.SeedIngestor.Service;

import com.agent.SeedIngestor.Model.AgentPersona;
import com.agent.SeedIngestor.Model.InteractionLog;
import com.agent.SeedIngestor.Repository.AgentPersonaRepository;
import com.agent.SeedIngestor.Repository.InteractionLogRepository;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.ollama.api.OllamaChatOptions;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class AgentDebateService {

    private final ChatClient chatClient;
    private final AgentPersonaRepository personaRepository;
    private final InteractionLogRepository logRepository;

    public AgentDebateService(ChatClient.Builder builder,
                              AgentPersonaRepository personaRepository,
                              InteractionLogRepository logRepository) {
        this.chatClient = builder.build();
        this.personaRepository = personaRepository;
        this.logRepository = logRepository;
    }

    public void startDebate(String topicId) {
        List<AgentPersona> activeAgents = new ArrayList<>();
        personaRepository.findAll().forEach(activeAgents::add);

        if (activeAgents.isEmpty()) {
            System.out.println("⚠️ No agents found in Redis. Run Phase 2 first!");
            return;
        }

        int totalRounds = 3;
        System.out.println("\n==================================================");
        System.out.println("🎙️ STARTING " + totalRounds + "-ROUND DEBATE FOR: " + topicId);
        System.out.println("==================================================\n");

        // 1. STRICT SEQUENTIAL LOOP: Agents must take turns!
        for (int round = 1; round <= totalRounds; round++) {
            System.out.println(">>> ROUND " + round + " BEGINS <<<");
            System.out.println("--------------------------------------------------");

            for (AgentPersona agent : activeAgents) {

                // Fetch history
                List<InteractionLog> recentLogs = logRepository.findTop50BySimulationTopicOrderByTimestampDesc(topicId);
                String history = buildHistoryText(recentLogs);

                // 2. THE AGGRESSIVE PROMPT: Force it to speak naturally
                String prompt = """
                    You are in a live, spoken debate.
                    The topic is: '%s'
                    
                    Your Name: %s
                    Your Role: %s
                    Your Core Belief: %s
                    
                    Recent Conversation:
                    ---
                    %s
                    ---
                    
                    CRITICAL INSTRUCTIONS:
                    1. Respond directly to the person who spoke last. 
                    2. Speak in the first person (e.g., "I disagree because...").
                    3. Do NOT output JSON. Do NOT use brackets { or }. 
                    4. Do NOT use labels like "speaker:" or "argument:". 
                    5. Just write the exact conversational paragraph you want to say out loud.
                    """.formatted(topicId, agent.getName(), agent.getRole(), agent.getCoreBelief(), history);

                try {
                    String reply = chatClient.prompt()
                            .user(prompt)
                            .options(OllamaChatOptions.builder()
                                    .model("llama3.2")
                                    .numCtx(8192)
                                    .numPredict(1024)
                                    .build())
                            .call()
                            .content();

                    // 3. DEFENSIVE JAVA CLEANUP: Strip out any hallucinatory brackets
                    reply = reply.replace("{", "")
                            .replace("}", "")
                            .replace("argument:", "")
                            .replace("speaker:", "")
                            .replace(agent.getName() + ":", "")
                            .trim();

                    // 4. Save and Print
                    if (!reply.isEmpty()) {
                        InteractionLog newLog = new InteractionLog(topicId, agent.getName(), agent.getRole(), reply);
                        logRepository.save(newLog);
                        System.out.println("[" + agent.getName() + "]: " + reply + "\n");
                    } else {
                        System.out.println("[" + agent.getName() + "]: (Remained silent)\n");
                    }

                } catch (Exception e) {
                    System.err.println("❌ " + agent.getName() + " failed to respond: " + e.getMessage());
                }
            }
        }
        System.out.println("==================================================");
        System.out.println("🏁 DEBATE CONCLUDED!");
        System.out.println("==================================================\n");

        // --- NEW: Drop a Kill Switch flag into PostgreSQL ---
        InteractionLog endLog = new InteractionLog(topicId, "SYSTEM", "Moderator", "END_OF_DEBATE");
        logRepository.save(endLog);
    }

    private String buildHistoryText(List<InteractionLog> logs) {
        if (logs.isEmpty()) {
            return "You are the first to speak. State your opening argument!";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = logs.size() - 1; i >= 0; i--) {
            InteractionLog log = logs.get(i);
            sb.append(log.getAgentName()).append(": ").append(log.getMessage()).append("\n\n");
        }
        return sb.toString();
    }
}
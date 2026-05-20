package com.agent.SeedIngestor.Service;

import com.agent.SeedIngestor.Model.AgentPersona;
import com.agent.SeedIngestor.Repository.AgentPersonaRepository;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.ollama.api.OllamaChatOptions;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class PersonaFactoryService {

    private final ChatClient chatClient;
    private final ObjectMapper objectMapper;
    private final AgentPersonaRepository redisRepository;

    public PersonaFactoryService(ChatClient.Builder builder, ObjectMapper objectMapper, AgentPersonaRepository redisRepository) {
        this.chatClient = builder.build();
        this.objectMapper = objectMapper;
        this.redisRepository = redisRepository;
    }

    public void generateSwarm(String topic, int agentCount) {
        String prompt = """
        You are a master sociologist. The topic is: '%s'
        Generate %d highly opinionated personas.
        
        Return ONLY a JSON array. 
        Example format:
        [
          {
            "name": "John",
            "role": "Teacher",
            "coreBelief": "Education is key.",
            "systemPrompt": "You are John..."
          },
          {
            "name": "Meena",
            "role": "Carpenter",
            "coreBelief": "Daily wages are good.",
            "systemPrompt": "You are Meena...."
          } ,
          {
            "name": "Anirudh",
            "role": "Banker",
            "coreBelief": "AI will eat his job in near future",
            "systemPrompt": "You are Anirudh...."
          }
        ]
        """.formatted(topic, agentCount);

        try {
            String rawJson = chatClient.prompt()
                    .user(prompt)
                    .options(OllamaChatOptions.builder()
                            .model("llama3.2")
                            .numCtx(8192)
                            .numPredict(4096)
                            .format("json")
                            .build())
                    .call()
                    .content();

            System.out.println("=== RAW AI OUTPUT ===");
            System.out.println(rawJson);

            // Parse the JSON securely
            JsonNode rootNode = objectMapper.readTree(rawJson);
            List<AgentPersona> generatedAgents = new ArrayList<>();

            if (rootNode.isArray()) {
                generatedAgents = objectMapper.convertValue(
                        rootNode,
                        new TypeReference<List<AgentPersona>>() {}
                );
            } else if (rootNode.isObject()) {
                if (rootNode.has("personas") && rootNode.get("personas").isArray()) {
                    generatedAgents = objectMapper.convertValue(
                            rootNode.get("personas"),
                            new TypeReference<List<AgentPersona>>() {}
                    );
                    System.out.println("Notice: AI wrapped the array. Extracted successfully.");
                } else {
                    // ---------------------------------------------------------
                    // ADDED: THE NEW MAP EXTRACTING LOGIC (SCENARIO C)
                    // ---------------------------------------------------------
                    boolean isMapOfObjects = true;
                    // Check if all the children inside this object are ALSO objects
                    for (JsonNode child : rootNode) {
                        if (!child.isObject()) {
                            isMapOfObjects = false;
                            break;
                        }
                    }

                    if (isMapOfObjects && !rootNode.isEmpty()) {
                        System.out.println("Notice: AI returned a Map of objects. Extracting values...");
                        // Loop through "persona1", "persona2", etc., and map the contents
                        for (JsonNode child : rootNode) {
                            AgentPersona mappedAgent = objectMapper.convertValue(child, AgentPersona.class);
                            generatedAgents.add(mappedAgent);
                        }
                    } else {
                        // Fallback: It actually is just one single agent {...}
                        AgentPersona singleAgent = objectMapper.convertValue(rootNode, AgentPersona.class);
                        generatedAgents.add(singleAgent);
                        System.out.println("Notice: AI returned a single object. Handled successfully.");
                    }
                }
            }

            // ---------------------------------------------------------
            // ADDED: CLEAN UP NULL AGENTS
            // ---------------------------------------------------------
            // Remove any agents that accidentally mapped as entirely null before saving
            generatedAgents.removeIf(agent -> agent.getName() == null && agent.getRole() == null);

            System.out.println("Successfully parsed " + generatedAgents.size() + " valid agents!");

            // ---------------------------------------------------------
            // 3. SAVE TO REDIS
            // ---------------------------------------------------------
            if (!generatedAgents.isEmpty()) {
                redisRepository.saveAll(generatedAgents);
                System.out.println("✅ Successfully saved all agents to Redis!");
            } else {
                System.out.println("⚠️ No valid agents were generated to save.");
            }

        } catch (Exception e) {
            System.err.println("❌ Generation or Mapping failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public Iterable<AgentPersona> getAllActiveAgents() {
        return redisRepository.findAll();
    }
}
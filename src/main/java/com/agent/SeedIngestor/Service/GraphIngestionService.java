package com.agent.SeedIngestor.Service;

import com.agent.SeedIngestor.Model.KnowledgeNode;
import com.agent.SeedIngestor.Repository.KnowledgeNodeRepository;
import com.agent.SeedIngestor.Utils.GraphExtractionResult;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class GraphIngestionService {

    private final ChatClient chatClient;
    private final KnowledgeNodeRepository repository;

    public GraphIngestionService(ChatClient.Builder builder, KnowledgeNodeRepository repository) {
        this.chatClient = builder.build();
        this.repository = repository;
    }

    public void processArticle(String articleText) {
        // 1. Tell Spring AI what format we want back
        var converter = new BeanOutputConverter<>(GraphExtractionResult.class);
        String formatInstructions = converter.getFormat();

        // 2. The Prompt
        String prompt = """
            You are a data extraction expert. Analyze the following text.
            Extract all key entities (People, Organizations, Locations, Concepts).
            Then, extract the relationships between these entities.
            
            Text to analyze:
            {text}
            
            {format}
            """;

        // 3. Call the LLM
        String response = chatClient.prompt()
                .user(u -> u.text(prompt)
                        .param("text", articleText)
                        .param("format", formatInstructions))
                .call()
                .content();

        // 4. Convert JSON string back to our Java Record
        GraphExtractionResult result = converter.convert(response);

        // 5. Save to Neo4j
        saveToGraphDatabase(result);
    }

    private void saveToGraphDatabase(GraphExtractionResult result) {
        Map<String, KnowledgeNode> nodeCache = new HashMap<>();

        // First pass: Create all nodes
        for (var entity : result.entities()) {
            KnowledgeNode node = new KnowledgeNode(entity.name(), entity.type(), entity.description());
            nodeCache.put(entity.name(), node);
        }

        // Second pass: Create relationships
        for (var relation : result.relations()) {
            KnowledgeNode source = nodeCache.get(relation.sourceName());
            KnowledgeNode target = nodeCache.get(relation.targetName());

            if (source != null && target != null) {
                source.addRelationship(target);
            }
        }

        // Save everything to Neo4j
        repository.saveAll(nodeCache.values());
        System.out.println("Graph saved successfully!");
    }
}

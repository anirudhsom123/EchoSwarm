package com.agent.SeedIngestor.Model;

import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;
import org.springframework.data.neo4j.core.schema.Relationship;
import java.util.HashSet;
import java.util.Set;

@Node("Entity")
public class KnowledgeNode {

    @Id
    private String name; // e.g., "Elon Musk"
    private String type; // e.g., "PERSON", "ORGANIZATION", "CONCEPT"
    private String description;

    // This creates the directional edge in the graph
    @Relationship(type = "INTERACTS_WITH")
    private Set<KnowledgeNode> relatedNodes = new HashSet<>();

    // Constructors, Getters, and Setters omitted for brevity
    public KnowledgeNode(String name, String type, String description) {
        this.name = name;
        this.type = type;
        this.description = description;
    }

    public void addRelationship(KnowledgeNode node) {
        this.relatedNodes.add(node);
    }
}

package com.agent.SeedIngestor.Repository;

import com.agent.SeedIngestor.Model.KnowledgeNode;
import org.springframework.data.neo4j.repository.Neo4jRepository;

public interface KnowledgeNodeRepository extends Neo4jRepository<KnowledgeNode, String> {
}

package com.agent.SeedIngestor.Repository;

import com.agent.SeedIngestor.Model.AgentPersona;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AgentPersonaRepository extends CrudRepository<AgentPersona, String> {
}

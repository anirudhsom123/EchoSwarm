package com.agent.SeedIngestor.Repository;


import com.agent.SeedIngestor.Model.InteractionLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface InteractionLogRepository extends JpaRepository<InteractionLog, Long> {

    List<InteractionLog> findTop50BySimulationTopicOrderByTimestampDesc(String topic);

    List<InteractionLog> findBySimulationTopicOrderByTimestampAsc(String topic);
}

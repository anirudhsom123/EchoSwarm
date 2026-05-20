package com.agent.SeedIngestor.Service;

import com.agent.SeedIngestor.Model.InteractionLog;
import com.agent.SeedIngestor.Repository.InteractionLogRepository;
import com.agent.SeedIngestor.Utils.PredictionReport;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OracleService {

    private final ChatClient chatClient;
    private final InteractionLogRepository logRepository;

    public OracleService(ChatClient.Builder builder, InteractionLogRepository logRepository) {
        this.chatClient = builder.build();
        this.logRepository = logRepository;
    }

    public PredictionReport generateReport(String topic) {
        System.out.println("Summoning the Oracle for topic: " + topic);

        // 1. Fetch the entire chronological history of the debate
        List<InteractionLog> fullDebateLog = logRepository.findBySimulationTopicOrderByTimestampAsc(topic);

        if (fullDebateLog.isEmpty()) {
            throw new RuntimeException("No simulation data found for topic: " + topic);
        }

        // 2. Compile the debate into a single context string
        StringBuilder debateTranscript = new StringBuilder();
        for (InteractionLog log : fullDebateLog) {
            debateTranscript.append("[")
                    .append(log.getAgentName())
                    .append(" - ")
                    .append(log.getAgentRole())
                    .append("]: ")
                    .append(log.getMessage())
                    .append("\n");
        }

        // 3. Prepare the JSON structure enforcer
        var converter = new BeanOutputConverter<>(PredictionReport.class);
        String formatInstructions = converter.getFormat();

        // 4. Craft the Supervisor Prompt
        String systemPrompt = """
            You are the 'Oracle', an advanced sociological AI. 
            Review the following transcript of a multi-agent swarm simulation regarding: {topic}.
            
            Your job is to act as an impartial observer. Analyze the flow of the debate, 
            how opinions shifted, and what the final state of the crowd is.
            
            Based on this simulation, predict the most likely real-world public reaction 
            if this event actually happened.
            
            {format}
            """;

        // 5. Call the LLM (Use a model with a large context window, like Gemini 1.5 Pro)
        String response = chatClient.prompt()
                .system(s -> s.text(systemPrompt)
                        .param("topic", topic)
                        .param("format", formatInstructions))
                .user(debateTranscript.toString())
                .call()
                .content();

        // 6. Convert the raw JSON string back into our Java Record
        return converter.convert(response);
    }
}

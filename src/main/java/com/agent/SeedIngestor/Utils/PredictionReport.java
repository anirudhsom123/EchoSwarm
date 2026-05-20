package com.agent.SeedIngestor.Utils;

import java.util.List;

public record PredictionReport(
        String topic,
        String emergentConsensus,
        List<String> minorityOpinions,
        List<String> predictedRealWorldRisks,
        String finalOraclePrediction
) {}

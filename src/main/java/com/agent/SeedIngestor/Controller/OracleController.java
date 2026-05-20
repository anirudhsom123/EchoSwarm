package com.agent.SeedIngestor.Controller;

import com.agent.SeedIngestor.Service.OracleService;
import com.agent.SeedIngestor.Utils.PredictionReport;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@CrossOrigin(origins = "*") // <-- CRITICAL FIX HERE
@RequestMapping("/api/v1/oracle")
public class OracleController {

    private final OracleService oracleService;

    public OracleController(OracleService oracleService) {
        this.oracleService = oracleService;
    }

    // Force it to be a POST request
    @PostMapping("/report")
    public ResponseEntity<PredictionReport> getSimulationReport(@RequestBody Map<String, String> payload) {
        String topicId = payload.get("topicId");
        PredictionReport report = oracleService.generateReport(topicId);
        return ResponseEntity.ok(report);
    }
}
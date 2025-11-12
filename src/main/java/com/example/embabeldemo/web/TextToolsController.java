package com.example.embabeldemo.web;

import com.embabel.agent.core.Agent;
import com.embabel.agent.core.AgentPlatform;
import com.embabel.agent.core.AgentProcess;
import com.embabel.agent.core.ProcessOptions;
import com.embabel.agent.domain.io.UserInput;
import com.example.embabeldemo.domain.TextAnalysis;
import com.example.embabeldemo.domain.TextSummary;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/text-tools")
public class TextToolsController {

    private final AgentPlatform platform;

    public TextToolsController(AgentPlatform platform) {
        this.platform = platform;
    }

    public record TextRequest(String text) {}

    @PostMapping("/summarize")
    public ResponseEntity<?> summarize(@RequestBody TextRequest req) {
        if (req == null || req.text() == null || req.text().isBlank()) {
            return ResponseEntity.badRequest().body("Field 'text' is required");
        }

        Optional<Agent> agentOpt = platform.agents().stream()
                .filter(a -> "text-tools-agent".equals(a.getName()))
                .findFirst();
        if (agentOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body("Agent 'text-tools-agent' not deployed");
        }

        AgentProcess process = platform.createAgentProcessFrom(agentOpt.get(), ProcessOptions.DEFAULT,
                new UserInput(req.text()));
        // Run synchronously
        process.run();

        TextSummary summary = process.resultOfType(TextSummary.class);
        if (summary == null) {
            // Fallback: try to return analysis if summary wasn't produced
            TextAnalysis analysis = process.resultOfType(TextAnalysis.class);
            if (analysis != null) {
                return ResponseEntity.ok(new TextSummary(analysis.originalText(), "No summary produced"));
            }
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("No result produced by agent");
        }
        return ResponseEntity.ok(summary);
    }

    @PostMapping("/analyze")
    public ResponseEntity<?> analyze(@RequestBody TextRequest req) {
        if (req == null || req.text() == null || req.text().isBlank()) {
            return ResponseEntity.badRequest().body("Field 'text' is required");
        }

        Optional<Agent> agentOpt = platform.agents().stream()
                .filter(a -> "text-tools-agent".equals(a.getName()))
                .findFirst();
        if (agentOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body("Agent 'text-tools-agent' not deployed");
        }

        AgentProcess process = platform.createAgentProcessFrom(agentOpt.get(), ProcessOptions.DEFAULT,
                new UserInput(req.text()));
        process.run();
        TextAnalysis analysis = process.resultOfType(TextAnalysis.class);
        if (analysis == null) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("No analysis produced by agent");
        }
        return ResponseEntity.ok(analysis);
    }
}


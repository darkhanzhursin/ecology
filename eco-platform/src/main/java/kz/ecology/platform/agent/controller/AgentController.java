package kz.ecology.platform.agent.controller;

import kz.ecology.platform.agent.core.AgentOrchestrator;
import kz.ecology.platform.agent.core.AgentResponse;
import kz.ecology.platform.agent.dto.ChatRequest;
import kz.ecology.platform.agent.dto.StartSessionRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/agent")
@RequiredArgsConstructor
public class AgentController {

    private final AgentOrchestrator orchestrator;

    @GetMapping("/reports")
    public ResponseEntity<List<Map<String, String>>> getAvailableReports() {
        return ResponseEntity.ok(orchestrator.getAvailableReports());
    }

    @PostMapping("/session")
    public ResponseEntity<AgentResponse> startSession(@RequestBody StartSessionRequest request) {
        // MVP: userId hardcoded, will come from auth later
        UUID userId = UUID.randomUUID();
        AgentResponse response = orchestrator.startSession(
                request.getReportType(), userId, request.getOrganizationId());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/session/{conversationId}/message")
    public ResponseEntity<AgentResponse> sendMessage(
            @PathVariable UUID conversationId,
            @RequestBody ChatRequest request) {
        AgentResponse response = orchestrator.processMessage(conversationId, request.getMessage());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/session/{conversationId}/next-step")
    public ResponseEntity<AgentResponse> nextStep(@PathVariable UUID conversationId) {
        AgentResponse response = orchestrator.advanceStep(conversationId);
        return ResponseEntity.ok(response);
    }
}

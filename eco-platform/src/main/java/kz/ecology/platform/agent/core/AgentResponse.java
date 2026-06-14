package kz.ecology.platform.agent.core;

import kz.ecology.platform.rag.dto.RagResult;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AgentResponse {
    private java.util.UUID conversationId;
    private String message;
    private String currentStep;
    private int stepNumber;
    private int totalSteps;
    private boolean completed;
    private List<RagResult.Source> sources;
}

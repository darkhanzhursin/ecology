package kz.ecology.platform.agent.core;

import lombok.Builder;
import lombok.Data;
import org.springframework.ai.chat.messages.Message;

import java.util.*;

@Data
@Builder
public class AgentContext {
    private UUID conversationId;
    private UUID reportId;
    private UUID userId;
    private UUID organizationId;
    private ReportType reportType;

    @Builder.Default
    private List<Message> conversationHistory = new ArrayList<>();

    @Builder.Default
    private Map<String, Object> collectedData = new LinkedHashMap<>();

    @Builder.Default
    private int currentStep = 0;
}

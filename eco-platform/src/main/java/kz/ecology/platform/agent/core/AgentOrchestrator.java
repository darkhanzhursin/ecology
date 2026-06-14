package kz.ecology.platform.agent.core;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Slf4j
public class AgentOrchestrator {

    private final Map<ReportType, ReportAgent> agents;
    private final Map<UUID, AgentContext> activeContexts = new ConcurrentHashMap<>();

    public AgentOrchestrator(List<ReportAgent> agentList) {
        this.agents = new EnumMap<>(ReportType.class);
        for (ReportAgent agent : agentList) {
            agents.put(agent.getReportType(), agent);
            log.info("Registered agent: {}", agent.getReportType().getShortName());
        }
    }

    /**
     * Начинает новую сессию с агентом.
     */
    public AgentResponse startSession(ReportType reportType, UUID userId, UUID organizationId) {
        ReportAgent agent = getAgent(reportType);

        AgentContext context = AgentContext.builder()
                .conversationId(UUID.randomUUID())
                .reportType(reportType)
                .userId(userId)
                .organizationId(organizationId)
                .build();

        activeContexts.put(context.getConversationId(), context);
        log.info("Started session {} for agent {}", context.getConversationId(), reportType);

        AgentResponse response = agent.startConversation(context);
        response.setConversationId(context.getConversationId());
        return response;
    }

    /**
     * Обрабатывает сообщение пользователя в рамках существующей сессии.
     */
    public AgentResponse processMessage(UUID conversationId, String message) {
        AgentContext context = activeContexts.get(conversationId);
        if (context == null) {
            throw new IllegalArgumentException("Session not found: " + conversationId);
        }

        ReportAgent agent = getAgent(context.getReportType());
        return agent.processMessage(context, message);
    }

    /**
     * Переход к следующему шагу.
     */
    public AgentResponse advanceStep(UUID conversationId) {
        AgentContext context = activeContexts.get(conversationId);
        if (context == null) {
            throw new IllegalArgumentException("Session not found: " + conversationId);
        }

        ReportAgent agent = getAgent(context.getReportType());
        if (agent instanceof BaseReportAgent baseAgent) {
            baseAgent.advanceStep(context);
        }

        return AgentResponse.builder()
                .message("Переходим к следующему шагу: " + agent.getSteps().get(context.getCurrentStep()))
                .currentStep(agent.getSteps().get(context.getCurrentStep()))
                .stepNumber(context.getCurrentStep() + 1)
                .totalSteps(agent.getSteps().size())
                .completed(false)
                .build();
    }

    /**
     * Получает список всех доступных типов отчётов.
     */
    public List<Map<String, String>> getAvailableReports() {
        return Arrays.stream(ReportType.values())
                .map(rt -> Map.of(
                        "type", rt.name(),
                        "fullName", rt.getFullName(),
                        "shortName", rt.getShortName()
                ))
                .toList();
    }

    public AgentContext getContext(UUID conversationId) {
        return activeContexts.get(conversationId);
    }

    private ReportAgent getAgent(ReportType reportType) {
        ReportAgent agent = agents.get(reportType);
        if (agent == null) {
            throw new IllegalArgumentException("No agent found for report type: " + reportType);
        }
        return agent;
    }
}

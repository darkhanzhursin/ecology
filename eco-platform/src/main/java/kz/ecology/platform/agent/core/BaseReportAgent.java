package kz.ecology.platform.agent.core;

import kz.ecology.platform.rag.dto.RagResult;
import kz.ecology.platform.rag.generator.RagGenerator;
import kz.ecology.platform.rag.retriever.VectorRetriever;
import kz.ecology.platform.rag.retriever.VectorRetriever.RetrievedChunk;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;

import java.util.List;

/**
 * Базовая реализация агента с RAG-поддержкой и пошаговым workflow.
 */
@Slf4j
public abstract class BaseReportAgent implements ReportAgent {

    protected final VectorRetriever retriever;
    protected final RagGenerator generator;

    protected BaseReportAgent(VectorRetriever retriever, RagGenerator generator) {
        this.retriever = retriever;
        this.generator = generator;
    }

    @Override
    public AgentResponse startConversation(AgentContext context) {
        context.setCurrentStep(0);
        context.getConversationHistory().add(new SystemMessage(getSystemPrompt()));

        String greeting = """
                Здравствуйте! Я — ИИ-помощник по подготовке отчёта "%s".

                Я проведу вас через все этапы заполнения отчёта. На каждом шаге я буду запрашивать \
                необходимые данные и при необходимости ссылаться на нормативные документы РК.

                Этапы заполнения:
                %s

                Давайте начнём. %s
                """.formatted(
                getReportType().getFullName(),
                formatSteps(),
                getSteps().isEmpty() ? "" : getSteps().get(0)
        );

        context.getConversationHistory().add(new AssistantMessage(greeting));

        return AgentResponse.builder()
                .message(greeting)
                .currentStep(getSteps().isEmpty() ? "" : getSteps().get(0))
                .stepNumber(1)
                .totalSteps(getSteps().size())
                .completed(false)
                .build();
    }

    @Override
    public AgentResponse processMessage(AgentContext context, String userMessage) {
        context.getConversationHistory().add(new UserMessage(userMessage));

        // Retrieve relevant regulatory context
        List<RetrievedChunk> chunks = retriever.retrieve(buildRagQuery(context, userMessage));

        // Build sources for response
        List<RagResult.Source> sources = chunks.stream()
                .map(c -> RagResult.Source.builder()
                        .documentTitle(c.getDocumentTitle())
                        .chunkContent(c.getContent().substring(0, Math.min(200, c.getContent().length())) + "...")
                        .similarity(c.getSimilarity())
                        .build())
                .toList();

        // Generate response with conversation history + RAG context
        String response = generator.generateWithHistory(
                context.getConversationHistory(), userMessage, chunks);

        context.getConversationHistory().add(new AssistantMessage(response));

        // Advance step if appropriate
        boolean isLastStep = context.getCurrentStep() >= getSteps().size() - 1;

        return AgentResponse.builder()
                .message(response)
                .currentStep(getCurrentStepName(context))
                .stepNumber(context.getCurrentStep() + 1)
                .totalSteps(getSteps().size())
                .completed(isLastStep && isStepCompleted(context, userMessage))
                .sources(sources)
                .build();
    }

    /**
     * Формирует запрос к RAG с учётом текущего шага.
     */
    protected String buildRagQuery(AgentContext context, String userMessage) {
        String step = getCurrentStepName(context);
        return getReportType().getShortName() + " " + step + " " + userMessage;
    }

    /**
     * Проверяет, завершён ли текущий шаг (может переопределяться).
     */
    protected boolean isStepCompleted(AgentContext context, String userMessage) {
        return false; // По умолчанию шаг не завершается автоматически
    }

    /**
     * Переход к следующему шагу.
     */
    public void advanceStep(AgentContext context) {
        if (context.getCurrentStep() < getSteps().size() - 1) {
            context.setCurrentStep(context.getCurrentStep() + 1);
        }
    }

    private String getCurrentStepName(AgentContext context) {
        int step = context.getCurrentStep();
        if (step < getSteps().size()) {
            return getSteps().get(step);
        }
        return "Завершение";
    }

    private String formatSteps() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < getSteps().size(); i++) {
            sb.append(i + 1).append(". ").append(getSteps().get(i)).append("\n");
        }
        return sb.toString();
    }
}

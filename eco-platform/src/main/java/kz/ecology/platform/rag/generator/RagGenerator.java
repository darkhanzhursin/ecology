package kz.ecology.platform.rag.generator;

import kz.ecology.platform.rag.retriever.VectorRetriever.RetrievedChunk;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
public class RagGenerator {

    private final OllamaChatModel chatModel;

    private static final String SYSTEM_PROMPT = """
            Вы — эксперт по экологическому законодательству Республики Казахстан.
            Ваша задача — помогать экологам предприятий составлять экологические отчёты.

            Правила:
            1. Отвечайте ТОЛЬКО на основе предоставленного контекста из нормативных документов.
            2. Если в контексте нет достаточной информации, скажите об этом прямо.
            3. Цитируйте конкретные статьи, пункты и нормативные акты.
            4. Отвечайте на русском языке.
            5. Будьте точны в цифрах, нормативах и сроках.
            """;

    /**
     * Генерирует ответ на основе найденных chunks.
     */
    public String generate(String userQuery, List<RetrievedChunk> chunks) {
        String context = chunks.stream()
                .map(c -> "--- Документ: " + c.getDocumentTitle() + " ---\n" + c.getContent())
                .collect(Collectors.joining("\n\n"));

        String userPrompt = """
                Контекст из нормативных документов:
                %s

                Вопрос: %s

                Дайте подробный ответ, ссылаясь на конкретные нормативные документы из контекста.
                """.formatted(context, userQuery);

        Prompt prompt = new Prompt(List.of(
                new SystemMessage(SYSTEM_PROMPT),
                new UserMessage(userPrompt)
        ));

        var response = chatModel.call(prompt);
        return response.getResult().getOutput().getText();
    }

    /**
     * Генерирует ответ с учётом истории диалога (для агентов).
     */
    public String generateWithHistory(List<Message> conversationHistory, String userQuery, List<RetrievedChunk> chunks) {
        String context = chunks.stream()
                .map(c -> "--- " + c.getDocumentTitle() + " ---\n" + c.getContent())
                .collect(Collectors.joining("\n\n"));

        String augmentedQuery = """
                Контекст из нормативных документов:
                %s

                Вопрос пользователя: %s
                """.formatted(context, userQuery);

        List<Message> messages = new java.util.ArrayList<>(conversationHistory);
        messages.add(new UserMessage(augmentedQuery));

        Prompt prompt = new Prompt(messages);
        var response = chatModel.call(prompt);
        return response.getResult().getOutput().getText();
    }
}

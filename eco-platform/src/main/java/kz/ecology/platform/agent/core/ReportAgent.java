package kz.ecology.platform.agent.core;

/**
 * Интерфейс агента экологического отчёта.
 * Каждый агент ведёт пошаговый диалог с экологом,
 * собирает данные и формирует отчёт.
 */
public interface ReportAgent {

    /**
     * Тип отчёта, который обрабатывает агент.
     */
    ReportType getReportType();

    /**
     * Системный промпт агента — определяет его роль и знания.
     */
    String getSystemPrompt();

    /**
     * Список шагов заполнения отчёта.
     */
    java.util.List<String> getSteps();

    /**
     * Обрабатывает сообщение пользователя и возвращает ответ.
     */
    AgentResponse processMessage(AgentContext context, String userMessage);

    /**
     * Начинает новый диалог — приветствие и первый вопрос.
     */
    AgentResponse startConversation(AgentContext context);
}

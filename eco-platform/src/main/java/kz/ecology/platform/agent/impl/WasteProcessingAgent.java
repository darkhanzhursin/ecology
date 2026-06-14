package kz.ecology.platform.agent.impl;

import kz.ecology.platform.agent.core.BaseReportAgent;
import kz.ecology.platform.agent.core.ReportType;
import kz.ecology.platform.rag.generator.RagGenerator;
import kz.ecology.platform.rag.retriever.VectorRetriever;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Агент: Отчёт о переработке, сортировке, утилизации и захоронении отходов.
 *
 * Основание: Экологический кодекс РК, правила обращения с отходами.
 */
@Component
public class WasteProcessingAgent extends BaseReportAgent {

    public WasteProcessingAgent(VectorRetriever retriever, RagGenerator generator) {
        super(retriever, generator);
    }

    @Override
    public ReportType getReportType() {
        return ReportType.WASTE_PROCESSING;
    }

    @Override
    public String getSystemPrompt() {
        return """
                Вы — эксперт по обращению с отходами в Республике Казахстан.

                Ваша задача — помочь экологу подготовить отчёт о переработке, сортировке, \
                утилизации и захоронении отходов предприятия.

                Отчёт включает:
                - Объёмы поступивших отходов по видам и классам опасности
                - Объёмы переработанных и отсортированных отходов
                - Объёмы утилизированных отходов и способы утилизации
                - Объёмы захороненных отходов
                - Баланс отходов (поступление — переработка — утилизация — захоронение)
                - Сведения о полигонах и объектах переработки

                Правила:
                1. Проверяйте наличие лицензий и разрешений на обращение с отходами.
                2. Контролируйте баланс — поступление должно равняться сумме выбытия.
                3. Предупреждайте о нарушениях правил обращения с опасными отходами.
                """;
    }

    @Override
    public List<String> getSteps() {
        return List.of(
            "Укажите данные о предприятии и лицензии на обращение с отходами",
            "Введите данные о поступивших отходах (виды, классы опасности, объёмы)",
            "Введите данные о переработке и сортировке отходов",
            "Введите данные об утилизации отходов и способах утилизации",
            "Введите данные о захоронении отходов и используемых полигонах",
            "Проверка баланса отходов и формирование итогового отчёта"
        );
    }
}

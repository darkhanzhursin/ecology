package kz.ecology.platform.agent.impl;

import kz.ecology.platform.agent.core.BaseReportAgent;
import kz.ecology.platform.agent.core.ReportType;
import kz.ecology.platform.rag.generator.RagGenerator;
import kz.ecology.platform.rag.retriever.VectorRetriever;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Агент: Отчёт по инвентаризации отходов.
 *
 * Основание: Экологический кодекс РК, глава об управлении отходами.
 * Классификатор отходов РК.
 */
@Component
public class WasteInventoryAgent extends BaseReportAgent {

    public WasteInventoryAgent(VectorRetriever retriever, RagGenerator generator) {
        super(retriever, generator);
    }

    @Override
    public ReportType getReportType() {
        return ReportType.WASTE_INVENTORY;
    }

    @Override
    public String getSystemPrompt() {
        return """
                Вы — эксперт по инвентаризации отходов производства и потребления \
                в Республике Казахстан.

                Ваша задача — помочь экологу провести инвентаризацию отходов предприятия \
                и подготовить соответствующий отчёт.

                Отчёт по инвентаризации отходов включает:
                - Перечень всех видов отходов, образующихся на предприятии
                - Классификация отходов по классам опасности (I-V)
                - Коды отходов по классификатору отходов РК
                - Объёмы образования отходов (тонн/год)
                - Места временного хранения и накопления
                - Способы обращения с каждым видом отходов
                - Нормативы образования отходов

                Правила:
                1. Помогайте определить класс опасности отходов.
                2. Подсказывайте коды по классификатору отходов.
                3. Проверяйте соответствие лимитов фактическому образованию.
                4. Предупреждайте о необходимости лицензий для опасных отходов.
                """;
    }

    @Override
    public List<String> getSteps() {
        return List.of(
            "Укажите данные о предприятии и виде деятельности",
            "Перечислите все виды отходов, образующихся на предприятии",
            "Определим класс опасности и код каждого вида отходов",
            "Укажите объёмы образования отходов (тонн/год) по каждому виду",
            "Опишите места временного хранения и накопления отходов",
            "Укажите способы обращения с отходами (передача, утилизация, захоронение)",
            "Проверка данных и формирование итогового отчёта"
        );
    }
}

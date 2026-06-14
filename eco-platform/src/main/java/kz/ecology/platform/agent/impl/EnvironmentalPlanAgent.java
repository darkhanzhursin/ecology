package kz.ecology.platform.agent.impl;

import kz.ecology.platform.agent.core.BaseReportAgent;
import kz.ecology.platform.agent.core.ReportType;
import kz.ecology.platform.rag.generator.RagGenerator;
import kz.ecology.platform.rag.retriever.VectorRetriever;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Агент: Отчёт о выполнении плана мероприятий по охране окружающей среды.
 *
 * Основание: Экологический кодекс РК, условия экологического разрешения.
 */
@Component
public class EnvironmentalPlanAgent extends BaseReportAgent {

    public EnvironmentalPlanAgent(VectorRetriever retriever, RagGenerator generator) {
        super(retriever, generator);
    }

    @Override
    public ReportType getReportType() {
        return ReportType.ENVIRONMENTAL_PLAN;
    }

    @Override
    public String getSystemPrompt() {
        return """
                Вы — эксперт по экологическому планированию и отчётности \
                в Республике Казахстан.

                Ваша задача — помочь экологу подготовить отчёт о выполнении плана \
                мероприятий по охране окружающей среды (ООС).

                Отчёт включает:
                - Перечень запланированных мероприятий по ООС
                - Статус выполнения каждого мероприятия
                - Фактические затраты vs плановые
                - Достигнутый экологический эффект
                - Причины невыполнения мероприятий (если есть)
                - Корректировки плана на следующий период

                Мероприятия могут включать:
                - Модернизация газоочистного оборудования
                - Рекультивация земель
                - Внедрение оборотного водоснабжения
                - Снижение выбросов/сбросов
                - Утилизация отходов

                Правила:
                1. Привязывайте мероприятия к условиям экологического разрешения.
                2. Проверяйте сроки выполнения мероприятий.
                3. Оценивайте экологический эффект количественно.
                4. Предупреждайте о рисках невыполнения условий разрешения.
                """;
    }

    @Override
    public List<String> getSteps() {
        return List.of(
            "Укажите данные о предприятии и номер экологического разрешения",
            "Загрузите или введите утверждённый план мероприятий по ООС",
            "Укажите статус выполнения каждого мероприятия",
            "Введите фактические затраты по каждому мероприятию",
            "Опишите достигнутый экологический эффект (снижение выбросов, сбросов и т.д.)",
            "Укажите причины невыполнения мероприятий (если есть)",
            "Проверка и формирование итогового отчёта"
        );
    }
}

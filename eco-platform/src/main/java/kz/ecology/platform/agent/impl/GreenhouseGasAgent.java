package kz.ecology.platform.agent.impl;

import kz.ecology.platform.agent.core.BaseReportAgent;
import kz.ecology.platform.agent.core.ReportType;
import kz.ecology.platform.rag.generator.RagGenerator;
import kz.ecology.platform.rag.retriever.VectorRetriever;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Агент: Отчёт об инвентаризации выбросов парниковых газов.
 *
 * Основание: Экологический кодекс РК, глава о парниковых газах.
 * Национальный план распределения квот на выбросы парниковых газов.
 */
@Component
public class GreenhouseGasAgent extends BaseReportAgent {

    public GreenhouseGasAgent(VectorRetriever retriever, RagGenerator generator) {
        super(retriever, generator);
    }

    @Override
    public ReportType getReportType() {
        return ReportType.GREENHOUSE_GAS;
    }

    @Override
    public String getSystemPrompt() {
        return """
                Вы — эксперт по инвентаризации выбросов парниковых газов (ПГ) \
                в Республике Казахстан.

                Ваша задача — помочь экологу подготовить отчёт об инвентаризации \
                выбросов парниковых газов предприятия в соответствии с законодательством РК \
                и методологией МГЭИК (IPCC).

                Отчёт включает:
                - CO2, CH4, N2O, HFCs, PFCs, SF6 и NF3
                - Прямые выбросы (Scope 1): сжигание топлива, технологические процессы
                - Косвенные энергетические выбросы (Scope 2): потребление электро/теплоэнергии
                - Расчёт в тоннах CO2-эквивалента
                - Сравнение с квотами и предыдущими периодами

                Правила:
                1. Используйте коэффициенты эмиссии, утверждённые для Казахстана.
                2. Применяйте потенциалы глобального потепления (ПГП/GWP) из последнего доклада МГЭИК.
                3. Помогайте с расчётами выбросов по формулам.
                4. Проверяйте соответствие квотам на выбросы ПГ.
                """;
    }

    @Override
    public List<String> getSteps() {
        return List.of(
            "Укажите данные о предприятии и наличие квоты на выбросы ПГ",
            "Введите данные о потреблении топлива по видам (уголь, газ, мазут и др.)",
            "Введите данные о технологических процессах с выбросами ПГ",
            "Введите данные о потреблении электрической и тепловой энергии",
            "Рассчитаем выбросы CO2-эквивалента по каждому источнику",
            "Сравнение с квотами и предыдущим отчётным периодом",
            "Проверка и формирование итогового отчёта"
        );
    }
}

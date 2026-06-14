package kz.ecology.platform.agent.core;

import lombok.Getter;

@Getter
public enum ReportType {

    PEK("Отчёт по результатам производственного экологического контроля (ПЭК)",
        "Производственный экологический контроль"),

    WASTE_INVENTORY("Отчёт по инвентаризации отходов",
        "Инвентаризация отходов"),

    GREENHOUSE_GAS("Отчёт об инвентаризации выбросов парниковых газов",
        "Парниковые газы"),

    WASTE_PROCESSING("Отчёт о переработке, сортировке, утилизации и захоронении отходов",
        "Переработка отходов"),

    TP2_AIR("Отчёт 2-ТП (воздух)",
        "2-ТП воздух"),

    ENVIRONMENTAL_PLAN("Отчёт о выполнении плана мероприятий по охране окружающей среды",
        "План мероприятий ООС");

    private final String fullName;
    private final String shortName;

    ReportType(String fullName, String shortName) {
        this.fullName = fullName;
        this.shortName = shortName;
    }
}

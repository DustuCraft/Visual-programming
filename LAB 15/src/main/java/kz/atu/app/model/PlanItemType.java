package kz.atu.app.model;

/** Тип пункта плана поездки. */
public enum PlanItemType {
    ATTRACTION("Достопримечательность"),
    EXCURSION("Экскурсия"),
    TRANSPORT("Транспорт"),
    FOOD("Питание"),
    ENTERTAINMENT("Развлечение"),
    OTHER("Другое");

    private final String label;

    PlanItemType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static PlanItemType fromLabel(String label) {
        for (PlanItemType t : values()) {
            if (t.label.equals(label)) {
                return t;
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return label;
    }
}

package kz.atu.app.model;

/** Статус путёвки. */
public enum TripStatus {
    PLANNED("Планируется"),
    BOOKED("Забронирована"),
    COMPLETED("Завершена");

    private final String label;

    TripStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /** Возвращает статус по русскому названию или null, если название не найдено ("Все статусы"). */
    public static TripStatus fromLabel(String label) {
        for (TripStatus s : values()) {
            if (s.label.equals(label)) {
                return s;
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return label;
    }
}

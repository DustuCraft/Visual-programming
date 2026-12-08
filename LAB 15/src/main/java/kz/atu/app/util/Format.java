package kz.atu.app.util;

import javafx.util.StringConverter;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

/** Форматирование денег, дат и звёзд отеля. */
public final class Format {
    public static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    public static final DateTimeFormatter SHORT_DATE = DateTimeFormatter.ofPattern("dd.MM");

    private Format() {
    }

    public static String money(double value) {
        return String.format(Locale.US, "%,.0f", value).replace(',', ' ') + " ₸";
    }

    public static String date(LocalDate d) {
        return d == null ? "—" : d.format(DATE);
    }

    /** «20.01 — 26.01.2027» в пределах одного года, иначе обе даты полностью. */
    public static String range(LocalDate from, LocalDate to) {
        if (from == null || to == null) {
            return date(from) + " — " + date(to);
        }
        if (from.getYear() == to.getYear()) {
            return from.format(SHORT_DATE) + " — " + to.format(DATE);
        }
        return date(from) + " — " + date(to);
    }

    public static String stars(int count) {
        int n = Math.max(0, Math.min(5, count));
        return "★".repeat(n) + "☆".repeat(5 - n);
    }

    public static String nightsWord(int n) {
        int m100 = n % 100;
        int m10 = n % 10;
        if (m100 >= 11 && m100 <= 14) return n + " ночей";
        if (m10 == 1) return n + " ночь";
        if (m10 >= 2 && m10 <= 4) return n + " ночи";
        return n + " ночей";
    }

    /** Формат даты дд.мм.гггг для DatePicker (вместо американского по умолчанию). */
    public static StringConverter<LocalDate> dateConverter() {
        return new StringConverter<>() {
            @Override
            public String toString(LocalDate d) {
                return d == null ? "" : d.format(DATE);
            }

            @Override
            public LocalDate fromString(String text) {
                if (text == null || text.isBlank()) {
                    return null;
                }
                try {
                    return LocalDate.parse(text.trim(), DATE);
                } catch (DateTimeParseException e) {
                    return null;
                }
            }
        };
    }

    /** Разбор числа: допускает запятую и пробелы. Возвращает null, если разобрать нельзя. */
    public static Double parseNumber(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        try {
            return Double.parseDouble(text.trim().replace(" ", "").replace(',', '.'));
        } catch (NumberFormatException e) {
            return null;
        }
    }
}

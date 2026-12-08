package kz.atu.app.service;

import kz.atu.app.model.PlanItem;
import kz.atu.app.model.Trip;
import kz.atu.app.model.TripStatus;
import kz.atu.app.repository.TripRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/** Бизнес-логика: CRUD по путёвкам и пунктам плана, поиск, валидация, сохранение. */
public class TripService {
    private static final Pattern TIME = Pattern.compile("^([01]\\d|2[0-3]):[0-5]\\d$");

    private final TripRepository repository;
    private final List<Trip> trips;
    private final boolean firstRun;

    public TripService(TripRepository repository) {
        this.repository = repository;
        this.firstRun = !repository.exists();
        this.trips = new ArrayList<>(repository.load());
    }

    /** При самом первом запуске (файла данных ещё нет) добавляет демонстрационные путёвки. */
    public void seedDemoIfFirstRun() {
        if (firstRun && trips.isEmpty()) {
            trips.addAll(DemoData.create());
            save();
        }
    }

    public List<Trip> getAll() {
        return Collections.unmodifiableList(trips);
    }

    public void save() {
        repository.save(trips);
    }

    // ---------- путёвки ----------

    public void add(Trip trip) {
        trips.add(trip);
        save();
    }

    /** Переносит изменения из черновика в исходную путёвку и сохраняет. */
    public void update(Trip original, Trip edited) {
        original.copyFrom(edited);
        save();
    }

    public void remove(Trip trip) {
        trips.remove(trip);
        save();
    }

    /** Поиск по названию, городу, стране и отелю + фильтр по статусу (null = любой). */
    public List<Trip> search(String query, TripStatus status) {
        String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        List<Trip> result = new ArrayList<>();
        for (Trip t : trips) {
            if (status != null && t.getStatus() != status) {
                continue;
            }
            String haystack = (t.getTitle() + " " + t.getDestination() + " " + t.getCountry() + " " + t.getHotelName())
                    .toLowerCase(Locale.ROOT);
            if (q.isEmpty() || haystack.contains(q)) {
                result.add(t);
            }
        }
        result.sort(Comparator.comparing(Trip::getStartDate, Comparator.nullsLast(Comparator.naturalOrder())));
        return result;
    }

    // ---------- пункты плана ----------

    public void addItem(Trip trip, PlanItem item) {
        trip.getItems().add(item);
        save();
    }

    public void updateItem(PlanItem original, PlanItem edited) {
        original.copyFrom(edited);
        save();
    }

    public void removeItem(Trip trip, PlanItem item) {
        trip.getItems().remove(item);
        save();
    }

    // ---------- валидация ----------

    public List<String> validate(Trip t) {
        List<String> errors = new ArrayList<>();
        if (isBlank(t.getTitle())) {
            errors.add("Введите название путёвки.");
        } else if (t.getTitle().trim().length() > 80) {
            errors.add("Название не должно быть длиннее 80 символов.");
        }
        if (isBlank(t.getDestination())) {
            errors.add("Укажите город или регион назначения.");
        }
        if (isBlank(t.getCountry())) {
            errors.add("Укажите страну.");
        }
        if (t.getStartDate() == null) {
            errors.add("Выберите дату начала поездки.");
        }
        if (t.getEndDate() == null) {
            errors.add("Выберите дату окончания поездки.");
        }
        if (t.getStartDate() != null && t.getEndDate() != null && !t.getEndDate().isAfter(t.getStartDate())) {
            errors.add("Дата окончания должна быть позже даты начала.");
        }
        if (t.getTravelers() < 1 || t.getTravelers() > 50) {
            errors.add("Количество путешественников — от 1 до 50.");
        }
        if (t.getStatus() == null) {
            errors.add("Выберите статус путёвки.");
        }
        if (t.getHotelStars() < 1 || t.getHotelStars() > 5) {
            errors.add("Категория отеля — от 1 до 5 звёзд.");
        }
        if (t.getHotelPricePerNight() < 0) {
            errors.add("Цена за ночь не может быть отрицательной.");
        }
        return errors;
    }

    public List<String> validate(PlanItem item, Trip trip) {
        List<String> errors = new ArrayList<>();
        if (item.getType() == null) {
            errors.add("Выберите тип пункта плана.");
        }
        if (isBlank(item.getTitle())) {
            errors.add("Введите название пункта плана.");
        } else if (item.getTitle().trim().length() > 80) {
            errors.add("Название не должно быть длиннее 80 символов.");
        }
        LocalDate d = item.getDate();
        if (d == null) {
            errors.add("Выберите дату.");
        } else if (trip.getStartDate() != null && trip.getEndDate() != null
                && (d.isBefore(trip.getStartDate()) || d.isAfter(trip.getEndDate()))) {
            errors.add("Дата должна находиться внутри поездки (" + trip.getStartDate() + " — " + trip.getEndDate() + ").");
        }
        if (!item.getTime().isEmpty() && !TIME.matcher(item.getTime()).matches()) {
            errors.add("Время указывается в формате ЧЧ:ММ, например 09:30.");
        }
        if (item.getCost() < 0) {
            errors.add("Стоимость не может быть отрицательной.");
        }
        return errors;
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}

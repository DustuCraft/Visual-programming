package kz.atu.app;

import kz.atu.app.model.PlanItem;
import kz.atu.app.model.PlanItemType;
import kz.atu.app.model.Trip;
import kz.atu.app.model.TripStatus;
import kz.atu.app.repository.JsonTripRepository;
import kz.atu.app.service.TripService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TripServiceTest {
    @TempDir
    Path dir;
    TripService service;

    @BeforeEach
    void setUp() {
        service = new TripService(new JsonTripRepository(dir.resolve("trips.json")));
    }

    private Trip validTrip(String title, String city, TripStatus status) {
        Trip t = new Trip();
        t.setTitle(title);
        t.setDestination(city);
        t.setCountry("Италия");
        t.setStartDate(LocalDate.of(2027, 6, 1));
        t.setEndDate(LocalDate.of(2027, 6, 8));
        t.setStatus(status);
        return t;
    }

    @Test
    void validTripHasNoErrors() {
        assertTrue(service.validate(validTrip("Рим", "Рим", TripStatus.PLANNED)).isEmpty());
    }

    @Test
    void emptyTitleIsRejected() {
        Trip t = validTrip("  ", "Рим", TripStatus.PLANNED);
        assertFalse(service.validate(t).isEmpty());
    }

    @Test
    void endDateBeforeStartIsRejected() {
        Trip t = validTrip("Рим", "Рим", TripStatus.PLANNED);
        t.setEndDate(LocalDate.of(2027, 5, 1));
        assertFalse(service.validate(t).isEmpty());
    }

    @Test
    void planItemOutsideTripDatesIsRejected() {
        Trip t = validTrip("Рим", "Рим", TripStatus.PLANNED);
        PlanItem item = new PlanItem(PlanItemType.ATTRACTION, "Колизей", LocalDate.of(2027, 7, 1), "10:00", 0, "");
        assertFalse(service.validate(item, t).isEmpty());
        item.setDate(LocalDate.of(2027, 6, 3));
        assertTrue(service.validate(item, t).isEmpty());
    }

    @Test
    void badTimeFormatIsRejected() {
        Trip t = validTrip("Рим", "Рим", TripStatus.PLANNED);
        PlanItem item = new PlanItem(PlanItemType.FOOD, "Обед", LocalDate.of(2027, 6, 3), "25:99", 0, "");
        assertFalse(service.validate(item, t).isEmpty());
    }

    @Test
    void searchFindsByTextAndStatus() {
        service.add(validTrip("Римские каникулы", "Рим", TripStatus.PLANNED));
        service.add(validTrip("Осень в Венеции", "Венеция", TripStatus.BOOKED));

        assertEquals(2, service.search("", null).size());
        assertEquals(1, service.search("вене", null).size());
        assertEquals(1, service.search("", TripStatus.BOOKED).size());
        assertEquals(0, service.search("токио", null).size());
    }

    @Test
    void deleteRemovesTripAndPersists() {
        Trip t = validTrip("Рим", "Рим", TripStatus.PLANNED);
        service.add(t);
        service.remove(t);
        assertEquals(0, service.getAll().size());
        TripService reopened = new TripService(new JsonTripRepository(dir.resolve("trips.json")));
        assertEquals(0, reopened.getAll().size());
    }

    @Test
    void dataSurvivesRestartIncludingCyrillicAndPlan() {
        Trip t = validTrip("Замки Шотландии", "Эдинбург", TripStatus.BOOKED);
        t.setHotelName("Отель «Хайленд»");
        service.add(t);
        service.addItem(t, new PlanItem(PlanItemType.ATTRACTION, "Эйлен-Донан", LocalDate.of(2027, 6, 2), "10:00", 9000, "Фото"));

        TripService reopened = new TripService(new JsonTripRepository(dir.resolve("trips.json")));
        List<Trip> loaded = reopened.getAll();
        assertEquals(1, loaded.size());
        assertEquals("Замки Шотландии", loaded.get(0).getTitle());
        assertEquals("Отель «Хайленд»", loaded.get(0).getHotelName());
        assertEquals(LocalDate.of(2027, 6, 1), loaded.get(0).getStartDate());
        assertEquals("Эйлен-Донан", loaded.get(0).getItems().get(0).getTitle());
    }
}

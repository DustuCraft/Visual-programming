package kz.atu.app;

import kz.atu.app.model.PlanItem;
import kz.atu.app.model.PlanItemType;
import kz.atu.app.model.Trip;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TripModelTest {

    private Trip sampleTrip() {
        Trip t = new Trip();
        t.setStartDate(LocalDate.of(2027, 5, 10));
        t.setEndDate(LocalDate.of(2027, 5, 17));
        t.setTravelers(2);
        t.setHotelPricePerNight(10_000);
        t.getItems().add(new PlanItem(PlanItemType.ATTRACTION, "Замок", LocalDate.of(2027, 5, 12), "10:00", 5_000, ""));
        t.getItems().add(new PlanItem(PlanItemType.FOOD, "Ужин", LocalDate.of(2027, 5, 11), "19:00", 3_000, ""));
        return t;
    }

    @Test
    void nightsAreCountedBetweenDates() {
        assertEquals(7, sampleTrip().nights());
    }

    @Test
    void totalIncludesHotelAndPlanItems() {
        Trip t = sampleTrip();
        assertEquals(70_000, t.hotelTotal());
        assertEquals(8_000, t.itemsTotal());
        assertEquals(78_000, t.total());
        assertEquals(39_000, t.perPerson());
    }

    @Test
    void planItemsAreSortedByDate() {
        Trip t = sampleTrip();
        assertEquals("Ужин", t.sortedItems().get(0).getTitle());
        assertEquals("Замок", t.sortedItems().get(1).getTitle());
    }
}

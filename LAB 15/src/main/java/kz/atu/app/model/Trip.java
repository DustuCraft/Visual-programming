package kz.atu.app.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/** Путёвка: направление, даты, отель и план поездки. */
public class Trip {
    private String id = UUID.randomUUID().toString();
    private String title = "";
    private String destination = "";
    private String country = "";
    private LocalDate startDate;
    private LocalDate endDate;
    private int travelers = 1;
    private TripStatus status = TripStatus.PLANNED;
    /** Ключ фонового изображения (см. util.Backgrounds). */
    private String background = "scotland";

    private String hotelName = "";
    private int hotelStars = 3;
    private double hotelPricePerNight;

    private List<PlanItem> items = new ArrayList<>();

    public Trip() {
    }

    // ---------- вычисляемые значения ----------

    public int nights() {
        if (startDate == null || endDate == null) {
            return 0;
        }
        return (int) Math.max(0, ChronoUnit.DAYS.between(startDate, endDate));
    }

    public double hotelTotal() {
        return nights() * hotelPricePerNight;
    }

    public double itemsTotal() {
        double sum = 0;
        for (PlanItem i : getItems()) {
            sum += i.getCost();
        }
        return sum;
    }

    public double total() {
        return hotelTotal() + itemsTotal();
    }

    public double perPerson() {
        return travelers > 0 ? total() / travelers : total();
    }

    /** Пункты плана, отсортированные по дате и времени. */
    public List<PlanItem> sortedItems() {
        List<PlanItem> copy = new ArrayList<>(getItems());
        copy.sort(Comparator
                .comparing(PlanItem::getDate, Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(PlanItem::getTime));
        return copy;
    }

    // ---------- копирование для редактирования ----------

    /** Копия простых полей (без списка плана) — для формы редактирования. */
    public Trip copy() {
        Trip c = new Trip();
        c.id = id;
        c.copyFrom(this);
        c.items = items; // план редактируется отдельным окном и в форме не меняется
        return c;
    }

    public void copyFrom(Trip o) {
        this.title = o.title;
        this.destination = o.destination;
        this.country = o.country;
        this.startDate = o.startDate;
        this.endDate = o.endDate;
        this.travelers = o.travelers;
        this.status = o.status;
        this.background = o.background;
        this.hotelName = o.hotelName;
        this.hotelStars = o.hotelStars;
        this.hotelPricePerNight = o.hotelPricePerNight;
    }

    // ---------- getters / setters ----------

    public String getId() { return id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }
    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public int getTravelers() { return travelers; }
    public void setTravelers(int travelers) { this.travelers = travelers; }
    public TripStatus getStatus() { return status; }
    public void setStatus(TripStatus status) { this.status = status; }
    public String getBackground() { return background; }
    public void setBackground(String background) { this.background = background; }
    public String getHotelName() { return hotelName == null ? "" : hotelName; }
    public void setHotelName(String hotelName) { this.hotelName = hotelName; }
    public int getHotelStars() { return hotelStars; }
    public void setHotelStars(int hotelStars) { this.hotelStars = hotelStars; }
    public double getHotelPricePerNight() { return hotelPricePerNight; }
    public void setHotelPricePerNight(double p) { this.hotelPricePerNight = p; }

    public List<PlanItem> getItems() {
        if (items == null) {
            items = new ArrayList<>();
        }
        return items;
    }
}

package kz.atu.app.model;

import java.time.LocalDate;
import java.util.UUID;

/** Пункт плана поездки: достопримечательность, экскурсия, перелёт, ужин и т.д. */
public class PlanItem {
    private String id = UUID.randomUUID().toString();
    private PlanItemType type = PlanItemType.ATTRACTION;
    private String title = "";
    private LocalDate date;
    private String time = "";      // формат HH:mm, может быть пустым
    private double cost;
    private String notes = "";

    public PlanItem() {
    }

    public PlanItem(PlanItemType type, String title, LocalDate date, String time, double cost, String notes) {
        this.type = type;
        this.title = title;
        this.date = date;
        this.time = time;
        this.cost = cost;
        this.notes = notes;
    }

    public String getId() { return id; }
    public PlanItemType getType() { return type; }
    public void setType(PlanItemType type) { this.type = type; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public String getTime() { return time == null ? "" : time; }
    public void setTime(String time) { this.time = time; }
    public double getCost() { return cost; }
    public void setCost(double cost) { this.cost = cost; }
    public String getNotes() { return notes == null ? "" : notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public PlanItem copy() {
        PlanItem c = new PlanItem();
        c.id = id;
        c.copyFrom(this);
        return c;
    }

    public void copyFrom(PlanItem o) {
        this.type = o.type;
        this.title = o.title;
        this.date = o.date;
        this.time = o.time;
        this.cost = o.cost;
        this.notes = o.notes;
    }
}

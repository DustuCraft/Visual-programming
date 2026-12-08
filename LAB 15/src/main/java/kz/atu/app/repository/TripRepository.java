package kz.atu.app.repository;

import kz.atu.app.model.Trip;

import java.util.List;

public interface TripRepository {
    /** Есть ли уже сохранённые данные (нужно, чтобы понять — это первый запуск или нет). */
    boolean exists();

    List<Trip> load();

    void save(List<Trip> trips);
}

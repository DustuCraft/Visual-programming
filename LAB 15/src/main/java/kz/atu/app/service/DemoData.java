package kz.atu.app.service;

import kz.atu.app.model.PlanItem;
import kz.atu.app.model.PlanItemType;
import kz.atu.app.model.Trip;
import kz.atu.app.model.TripStatus;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static kz.atu.app.model.PlanItemType.ATTRACTION;
import static kz.atu.app.model.PlanItemType.ENTERTAINMENT;
import static kz.atu.app.model.PlanItemType.EXCURSION;
import static kz.atu.app.model.PlanItemType.FOOD;
import static kz.atu.app.model.PlanItemType.TRANSPORT;

/** Демонстрационные данные для первого запуска. Цены в тенге, условные. */
final class DemoData {
    private DemoData() {
    }

    static List<Trip> create() {
        List<Trip> list = new ArrayList<>();

        Trip scotland = trip("Замки Шотландии", "Эдинбург и Хайленд", "Великобритания",
                LocalDate.of(2027, 5, 10), LocalDate.of(2027, 5, 17), 2, TripStatus.BOOKED,
                "scotland", "Highland Castle Hotel", 5, 98000);
        add(scotland, ATTRACTION, "Замок Эйлен-Донан", 2027, 5, 12, "10:00", 9000, "Самый фотогеничный замок Шотландии");
        add(scotland, ATTRACTION, "Эдинбургский замок", 2027, 5, 11, "11:30", 14000, "Заказать билеты онлайн");
        add(scotland, EXCURSION, "Поездка на остров Скай", 2027, 5, 13, "08:00", 35000, "Целый день, взять дождевик");
        add(scotland, TRANSPORT, "Аренда авто Эдинбург — Инвернесс", 2027, 5, 12, "07:30", 60000, "Левостороннее движение");
        add(scotland, FOOD, "Ужин в Old Town", 2027, 5, 11, "19:30", 22000, "Попробовать хаггис");
        list.add(scotland);

        Trip budapest = trip("Будапешт у Дуная", "Будапешт", "Венгрия",
                LocalDate.of(2027, 4, 3), LocalDate.of(2027, 4, 8), 2, TripStatus.PLANNED,
                "budapest", "Danube View Hotel", 4, 52000);
        add(budapest, ATTRACTION, "Мост Свободы и набережная", 2027, 4, 4, "10:00", 0, "Пешая прогулка");
        add(budapest, ATTRACTION, "Парламент Венгрии", 2027, 4, 5, "12:00", 8000, "Экскурсия на русском");
        add(budapest, ENTERTAINMENT, "Термальные купальни Сечени", 2027, 4, 6, "15:00", 12000, "Взять сланцы и полотенце");
        add(budapest, EXCURSION, "Вечерний круиз по Дунаю", 2027, 4, 5, "20:00", 15000, "");
        list.add(budapest);

        Trip cinque = trip("Яркие деревни Чинкве-Терре", "Манарола", "Италия",
                LocalDate.of(2027, 6, 14), LocalDate.of(2027, 6, 20), 2, TripStatus.PLANNED,
                "cinque-terre", "Hotel Marina Piccola", 3, 64000);
        add(cinque, ATTRACTION, "Смотровая площадка Манаролы", 2027, 6, 15, "18:30", 0, "Закат");
        add(cinque, TRANSPORT, "Карта Cinque Terre Card (поезда)", 2027, 6, 15, "", 11000, "На 3 дня");
        add(cinque, EXCURSION, "Тропа Via dell'Amore", 2027, 6, 17, "09:00", 5000, "Удобная обувь");
        add(cinque, FOOD, "Дегустация вин Шакетра", 2027, 6, 18, "17:00", 18000, "");
        list.add(cinque);

        Trip norway = trip("Охота за северным сиянием", "Тромсё", "Норвегия",
                LocalDate.of(2027, 1, 20), LocalDate.of(2027, 1, 26), 2, TripStatus.COMPLETED,
                "norway", "Arctic Lights Lodge", 4, 87000);
        add(norway, EXCURSION, "Ночная охота за сиянием", 2027, 1, 21, "21:00", 38000, "Тёплая одежда обязательна");
        add(norway, ATTRACTION, "Арктический собор", 2027, 1, 22, "14:00", 3000, "");
        add(norway, ENTERTAINMENT, "Катание на собачьих упряжках", 2027, 1, 23, "11:00", 45000, "");
        list.add(norway);

        Trip rio = trip("Карнавальное Рио", "Рио-де-Жанейро", "Бразилия",
                LocalDate.of(2027, 9, 5), LocalDate.of(2027, 9, 14), 3, TripStatus.PLANNED,
                "rio", "Copacabana Beach Hotel", 4, 74000);
        add(rio, ATTRACTION, "Статуя Христа-Искупителя", 2027, 9, 6, "09:00", 12000, "Подняться на поезде");
        add(rio, ATTRACTION, "Гора Сахарная Голова", 2027, 9, 8, "16:00", 14000, "Ехать к закату");
        add(rio, ENTERTAINMENT, "Урок самбы", 2027, 9, 10, "19:00", 10000, "");
        add(rio, FOOD, "Фейжоада в Санта-Терезе", 2027, 9, 9, "13:30", 9000, "");
        list.add(rio);

        Trip komodo = trip("Острова Комодо", "Лабуан-Баджо", "Индонезия",
                LocalDate.of(2027, 7, 8), LocalDate.of(2027, 7, 16), 2, TripStatus.BOOKED,
                "komodo", "Flores Bay Resort", 4, 58000);
        add(komodo, EXCURSION, "Круиз на традиционной лодке", 2027, 7, 10, "08:00", 70000, "Два дня, с ночёвкой на борту");
        add(komodo, ATTRACTION, "Национальный парк Комодо", 2027, 7, 10, "11:00", 15000, "Встреча с драконами");
        add(komodo, ENTERTAINMENT, "Снорклинг у розового пляжа", 2027, 7, 11, "10:00", 8000, "");
        add(komodo, TRANSPORT, "Перелёт Бали — Лабуан-Баджо", 2027, 7, 8, "06:45", 48000, "");
        list.add(komodo);

        return list;
    }

    private static Trip trip(String title, String destination, String country, LocalDate from, LocalDate to,
                             int travelers, TripStatus status, String background,
                             String hotel, int stars, double pricePerNight) {
        Trip t = new Trip();
        t.setTitle(title);
        t.setDestination(destination);
        t.setCountry(country);
        t.setStartDate(from);
        t.setEndDate(to);
        t.setTravelers(travelers);
        t.setStatus(status);
        t.setBackground(background);
        t.setHotelName(hotel);
        t.setHotelStars(stars);
        t.setHotelPricePerNight(pricePerNight);
        return t;
    }

    private static void add(Trip t, PlanItemType type, String title, int y, int m, int d,
                            String time, double cost, String notes) {
        t.getItems().add(new PlanItem(type, title, LocalDate.of(y, m, d), time, cost, notes));
    }
}

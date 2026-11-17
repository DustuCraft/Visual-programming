package kz.atu.lab12.repository;

import kz.atu.lab12.util.PasswordUtil;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/** Подключение к SQLite, создание схемы и начальные данные (демо). */
public final class Database {
    private static final String URL = "jdbc:sqlite:restaurants.db";

    private Database() {}

    public static Connection connect() throws SQLException {
        Connection c = DriverManager.getConnection(URL);
        try (Statement st = c.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");   // в SQLite включается для каждого соединения
        }
        return c;
    }

    public static void init() throws SQLException {
        String[] ddl = {
                """
                CREATE TABLE IF NOT EXISTS users (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    login TEXT NOT NULL UNIQUE,
                    password_hash TEXT NOT NULL,
                    display_name TEXT NOT NULL,
                    role TEXT NOT NULL CHECK (role IN ('USER','ADMIN'))
                )""",
                """
                CREATE TABLE IF NOT EXISTS restaurants (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL,
                    cuisine TEXT NOT NULL,
                    category TEXT NOT NULL,
                    address TEXT NOT NULL DEFAULT '',
                    lat REAL NOT NULL CHECK (lat BETWEEN -90 AND 90),
                    lon REAL NOT NULL CHECK (lon BETWEEN -180 AND 180)
                )""",
                """
                CREATE TABLE IF NOT EXISTS reviews (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    restaurant_id INTEGER NOT NULL REFERENCES restaurants(id) ON DELETE CASCADE,
                    user_id INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                    rating INTEGER NOT NULL CHECK (rating BETWEEN 1 AND 10),
                    comment TEXT NOT NULL,
                    status TEXT NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING','APPROVED','REJECTED')),
                    created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
                    UNIQUE (restaurant_id, user_id)
                )"""
        };
        try (Connection c = connect(); Statement st = c.createStatement()) {
            for (String sql : ddl) st.execute(sql);
        }
        seed();
    }

    private static int count(Connection c, String table) throws SQLException {
        try (Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM " + table)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private static void seed() throws SQLException {
        try (Connection c = connect()) {
            if (count(c, "users") == 0) {
                String sql = "INSERT INTO users(login, password_hash, display_name, role) VALUES (?, ?, ?, ?)";
                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    insertUser(ps, "user", "user123", "Ержанат Е.", "USER");
                    insertUser(ps, "admin", "admin123", "Администратор", "ADMIN");
                }
            }
            if (count(c, "restaurants") == 0) {
                seedRestaurants(c);
                seedReviews(c);
            }
        }
    }

    private static void insertUser(PreparedStatement ps, String login, String pass, String name, String role)
            throws SQLException {
        ps.setString(1, login);
        ps.setString(2, PasswordUtil.hash(pass));
        ps.setString(3, name);
        ps.setString(4, role);
        ps.executeUpdate();
    }

    // Названия реальные, но координаты приблизительные (демо-данные).
    private static final Object[][] RESTAURANTS = {
            {"Del Papa", "Итальянская", "PIZZERIA", "Алматы, центр (р-н пр. Достык)", 43.2380, 76.9575},
            {"Dodo Pizza", "Пицца", "PIZZERIA", "Алматы, центр", 43.2445, 76.9310},
            {"KFC", "Американская", "FASTFOOD", "Алматы, центр", 43.2520, 76.9455},
            {"Burger King", "Американская", "FASTFOOD", "Алматы, центр", 43.2345, 76.9425},
            {"Navat", "Казахская и узбекская", "KAZAKH", "Алматы, центр", 43.2478, 76.9395},
            {"Line Brew", "Европейская", "PUB", "Алматы, центр (р-н пр. Достык)", 43.2440, 76.9575},
            {"Rumi", "Восточная", "RESTAURANT", "Алматы, центр", 43.2265, 76.9540},
            {"Tanuki", "Японская", "SUSHI", "Алматы, центр", 43.2305, 76.9500},
            {"Yakitoriya", "Японская", "SUSHI", "Алматы, центр", 43.2412, 76.9440},
            {"Miso Ramen", "Японская", "RAMEN", "Алматы (демо-заведение)", 43.2330, 76.9330},
            {"Пекинская утка", "Китайская", "CHINESE", "Алматы (демо-заведение)", 43.2270, 76.9125},
            {"Paul", "Французская пекарня", "BAKERY", "Алматы, р-н Esentai Mall", 43.2188, 76.9282},
            {"Шоколадница", "Десерты", "CONFECTIONERY", "Алматы, центр", 43.2400, 76.9460},
            {"Kinopark 8 IMAX Esentai", "Кинотеатр", "CINEMA", "Алматы, р-н Esentai Mall", 43.2200, 76.9310},
            {"Chaplin Cinemas MEGA", "Кинотеатр", "CINEMA", "Алматы, ТРЦ MEGA Alma-Ata", 43.2020, 76.8930},
            {"Coffee Boom", "Кофе и завтраки", "COFFEE", "Алматы, центр", 43.2365, 76.9500},
    };

    private static void seedRestaurants(Connection c) throws SQLException {
        String sql = "INSERT INTO restaurants(name, cuisine, category, address, lat, lon) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (Object[] r : RESTAURANTS) {
                ps.setString(1, (String) r[0]);
                ps.setString(2, (String) r[1]);
                ps.setString(3, (String) r[2]);
                ps.setString(4, (String) r[3]);
                ps.setDouble(5, (Double) r[4]);
                ps.setDouble(6, (Double) r[5]);
                ps.executeUpdate();
            }
        }
    }

    // название, оценка 1..10, статус, текст
    private static final Object[][] REVIEWS = {
            {"Navat", 10, "APPROVED", "Лучший плов и самса в городе: большие порции, вежливый персонал, вкус как дома."},
            {"Del Papa", 9, "APPROVED", "Отличная пицца на тонком тесте, быстрая подача и приятная атмосфера. Обязательно вернёмся!"},
            {"Kinopark 8 IMAX Esentai", 9, "APPROVED", "Удобные кресла, отличный звук в IMAX. Попкорн свежий, но дорогой."},
            {"Tanuki", 8, "APPROVED", "Свежие роллы и вежливое обслуживание. Из минусов — вечером нужно бронировать столик."},
            {"Paul", 7, "APPROVED", "Вкусные круассаны и кофе, но цены выше среднего."},
            {"KFC", 6, "APPROVED", "Быстро и предсказуемо. В час пик приходится подождать заказ."},
            {"Шоколадница", 5, "APPROVED", "Десерты вкусные, но обслуживание медленное, а музыка слишком громкая."},
            {"Burger King", 3, "APPROVED", "Бургер был остывший, картофель пересолен. Ожидал большего."},
            {"Line Brew", 5, "PENDING", "Неплохое крафтовое пиво, но шумно и дорого. Закуски средние."},
            {"Coffee Boom", 1, "REJECTED", "Худшее место, не ходите! (отзыв без конкретики — отклонён модератором)"},
    };

    private static void seedReviews(Connection c) throws SQLException {
        String sql = """
                INSERT INTO reviews(restaurant_id, user_id, rating, comment, status)
                VALUES ((SELECT id FROM restaurants WHERE name = ?),
                        (SELECT id FROM users WHERE login = 'user'), ?, ?, ?)""";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (Object[] r : REVIEWS) {
                ps.setString(1, (String) r[0]);
                ps.setInt(2, (Integer) r[1]);
                ps.setString(3, (String) r[3]);
                ps.setString(4, (String) r[2]);
                ps.executeUpdate();
            }
        }
    }
}

package kz.atu.lab12.repository;

import kz.atu.lab12.model.Category;
import kz.atu.lab12.model.Restaurant;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RestaurantRepository {

    /** Рейтинг считается только по подтверждённым отзывам. */
    public List<Restaurant> findAll() throws SQLException {
        String sql = """
                SELECT r.id, r.name, r.cuisine, r.category, r.address, r.lat, r.lon,
                       COALESCE(AVG(CASE WHEN v.status = 'APPROVED' THEN v.rating END), 0) AS avg_rating,
                       COUNT(CASE WHEN v.status = 'APPROVED' THEN 1 END) AS cnt
                FROM restaurants r LEFT JOIN reviews v ON v.restaurant_id = r.id
                GROUP BY r.id ORDER BY r.id""";
        List<Restaurant> result = new ArrayList<>();
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(new Restaurant(rs.getInt("id"), rs.getString("name"), rs.getString("cuisine"),
                        Category.valueOf(rs.getString("category")), rs.getString("address"),
                        rs.getDouble("lat"), rs.getDouble("lon"),
                        rs.getDouble("avg_rating"), rs.getInt("cnt")));
            }
        }
        return result;
    }

    public void insert(String name, String cuisine, Category category, String address, double lat, double lon)
            throws SQLException {
        String sql = "INSERT INTO restaurants(name, cuisine, category, address, lat, lon) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, cuisine);
            ps.setString(3, category.name());
            ps.setString(4, address);
            ps.setDouble(5, lat);
            ps.setDouble(6, lon);
            ps.executeUpdate();
        }
    }

    public int update(int id, String name, String cuisine, Category category, String address, double lat, double lon)
            throws SQLException {
        String sql = "UPDATE restaurants SET name=?, cuisine=?, category=?, address=?, lat=?, lon=? WHERE id=?";
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, cuisine);
            ps.setString(3, category.name());
            ps.setString(4, address);
            ps.setDouble(5, lat);
            ps.setDouble(6, lon);
            ps.setInt(7, id);
            return ps.executeUpdate();
        }
    }

    public int delete(int id) throws SQLException {
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement("DELETE FROM restaurants WHERE id=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate();   // отзывы удаляются каскадно (ON DELETE CASCADE)
        }
    }
}

package kz.atu.lab12.repository;

import kz.atu.lab12.model.Review;
import kz.atu.lab12.model.ReviewStatus;
import kz.atu.lab12.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ReviewRepository {

    private static final String SELECT = """
            SELECT v.id, v.restaurant_id, r.name AS restaurant_name, v.user_id, u.display_name,
                   v.rating, v.comment, v.status, v.created_at
            FROM reviews v
            JOIN users u ON u.id = v.user_id
            JOIN restaurants r ON r.id = v.restaurant_id
            """;

    private List<Review> select(String tail, Object... params) throws SQLException {
        List<Review> result = new ArrayList<>();
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(SELECT + tail)) {
            for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String created = rs.getString("created_at");
                    result.add(new Review(rs.getInt("id"), rs.getInt("restaurant_id"),
                            rs.getString("restaurant_name"), rs.getInt("user_id"),
                            rs.getString("display_name"), rs.getInt("rating"), rs.getString("comment"),
                            ReviewStatus.valueOf(rs.getString("status")),
                            created == null ? "" : created.substring(0, Math.min(16, created.length()))));
                }
            }
        }
        return result;
    }

    /** Администратор видит все отзывы заведения, пользователь — подтверждённые и свой собственный. */
    public List<Review> findVisible(int restaurantId, User viewer) throws SQLException {
        return select("WHERE v.restaurant_id = ? AND (v.status = 'APPROVED' OR v.user_id = ? OR ? = 1) "
                        + "ORDER BY v.created_at DESC, v.id DESC",
                restaurantId, viewer.id(), viewer.isAdmin() ? 1 : 0);
    }

    /** Только подтверждённые — для окна на карте. */
    public List<Review> findApproved(int restaurantId) throws SQLException {
        return select("WHERE v.restaurant_id = ? AND v.status = 'APPROVED' ORDER BY v.created_at DESC, v.id DESC",
                restaurantId);
    }

    public Optional<Review> findOwn(int restaurantId, int userId) throws SQLException {
        return select("WHERE v.restaurant_id = ? AND v.user_id = ?", restaurantId, userId).stream().findFirst();
    }

    /** Все отзывы для модерации: сначала ожидающие проверки. */
    public List<Review> findForModeration() throws SQLException {
        return select("ORDER BY CASE v.status WHEN 'PENDING' THEN 0 ELSE 1 END, v.created_at DESC, v.id DESC");
    }

    public void insert(int restaurantId, int userId, int rating, String comment) throws SQLException {
        String sql = "INSERT INTO reviews(restaurant_id, user_id, rating, comment) VALUES (?, ?, ?, ?)";
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, restaurantId);
            ps.setInt(2, userId);
            ps.setInt(3, rating);
            ps.setString(4, comment);
            ps.executeUpdate();
        }
    }

    /** Пользователь меняет только свой отзыв; после изменения отзыв снова уходит на проверку. */
    public int update(int reviewId, int userId, int rating, String comment) throws SQLException {
        String sql = "UPDATE reviews SET rating=?, comment=?, status='PENDING', created_at=CURRENT_TIMESTAMP "
                + "WHERE id=? AND user_id=?";
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, rating);
            ps.setString(2, comment);
            ps.setInt(3, reviewId);
            ps.setInt(4, userId);
            return ps.executeUpdate();
        }
    }

    public int setStatus(int reviewId, ReviewStatus status) throws SQLException {
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement("UPDATE reviews SET status=? WHERE id=?")) {
            ps.setString(1, status.name());
            ps.setInt(2, reviewId);
            return ps.executeUpdate();
        }
    }

    public int delete(int reviewId) throws SQLException {
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement("DELETE FROM reviews WHERE id=?")) {
            ps.setInt(1, reviewId);
            return ps.executeUpdate();
        }
    }
}

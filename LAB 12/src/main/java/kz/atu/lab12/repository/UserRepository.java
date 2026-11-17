package kz.atu.lab12.repository;

import kz.atu.lab12.model.Role;
import kz.atu.lab12.model.User;
import kz.atu.lab12.util.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class UserRepository {

    public Optional<User> authenticate(String login, String password) throws SQLException {
        String sql = "SELECT id, login, password_hash, display_name, role FROM users WHERE login = ?";
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, login);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && PasswordUtil.verify(password, rs.getString("password_hash"))) {
                    return Optional.of(new User(rs.getInt("id"), rs.getString("login"),
                            rs.getString("display_name"), Role.valueOf(rs.getString("role"))));
                }
            }
        }
        return Optional.empty();
    }
}

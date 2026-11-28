package dao;

import config.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.User;

public class UserDao implements CrudDao<User> {

    @Override
    public List<User> findAll() throws SQLException {
        return cari("");
    }

    public List<User> cari(String keyword) throws SQLException {
        String sql = "SELECT * FROM users WHERE username ILIKE ? OR nama ILIKE ? ORDER BY role, nama";
        List<User> hasil = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(map(rs));
                }
            }
        }
        return hasil;
    }

    @Override
    public User findById(int id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement("SELECT * FROM users WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public User findByUsername(String username) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement("SELECT * FROM users WHERE username = ?")) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public boolean isUsernameDipakai(String username, int kecualiId) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement("SELECT 1 FROM users WHERE username = ? AND id <> ?")) {
            ps.setString(1, username);
            ps.setInt(2, kecualiId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public int hitungAdmin() throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM users WHERE role = 'ADMIN'");
                ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    @Override
    public void insert(User u) throws SQLException {
        String sql = "INSERT INTO users (username, password_hash, nama, role) VALUES (?,?,?,?)";
        try (Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getUsername());
            ps.setString(2, u.getPasswordHash());
            ps.setString(3, u.getNama());
            ps.setString(4, u.getRole());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    u.setId(rs.getInt(1));
                }
            }
        }
    }

    /** Password hanya diubah bila passwordHash tidak null. */
    @Override
    public void update(User u) throws SQLException {
        boolean gantiPassword = u.getPasswordHash() != null;
        String sql = gantiPassword
                ? "UPDATE users SET username=?, nama=?, role=?, password_hash=? WHERE id=?"
                : "UPDATE users SET username=?, nama=?, role=? WHERE id=?";
        try (Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            int i = 1;
            ps.setString(i++, u.getUsername());
            ps.setString(i++, u.getNama());
            ps.setString(i++, u.getRole());
            if (gantiPassword) {
                ps.setString(i++, u.getPasswordHash());
            }
            ps.setInt(i, u.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(int id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement("DELETE FROM users WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public boolean isDipakai(int id) throws SQLException {
        String sql = "SELECT 1 FROM peminjaman WHERE id_user = ? "
                + "UNION SELECT 1 FROM pengembalian WHERE id_user = ? LIMIT 1";
        try (Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setInt(2, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private User map(ResultSet rs) throws SQLException {
        return User.buat(rs.getString("role"), rs.getInt("id"), rs.getString("username"),
                rs.getString("password_hash"), rs.getString("nama"));
    }
}

package dao;

import config.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import model.LogAktivitas;

public class LogDao {

    /** Kegagalan menulis log tidak boleh menggagalkan proses utama. */
    public void catat(Integer idUser, String aksi, String keterangan) {
        String sql = "INSERT INTO log_aktivitas (id_user, aksi, keterangan) VALUES (?,?,?)";
        try (Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            if (idUser == null) {
                ps.setNull(1, Types.INTEGER);
            } else {
                ps.setInt(1, idUser);
            }
            ps.setString(2, aksi);
            ps.setString(3, keterangan.length() > 255 ? keterangan.substring(0, 255) : keterangan);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("[SIPUS] Gagal menulis log: " + e.getMessage());
        }
    }

    public List<LogAktivitas> findTerbaru(int batas) throws SQLException {
        String sql = "SELECT l.id, COALESCE(u.nama, '(user dihapus)') AS nama_user, l.aksi, l.keterangan, l.waktu "
                + "FROM log_aktivitas l LEFT JOIN users u ON u.id = l.id_user "
                + "ORDER BY l.waktu DESC, l.id DESC LIMIT ?";
        List<LogAktivitas> hasil = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, batas);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new LogAktivitas(rs.getInt("id"), rs.getString("nama_user"),
                            rs.getString("aksi"), rs.getString("keterangan"),
                            rs.getTimestamp("waktu").toLocalDateTime()));
                }
            }
        }
        return hasil;
    }
}

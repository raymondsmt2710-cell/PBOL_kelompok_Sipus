package dao;

import config.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.Anggota;
import util.Konstanta;

public class AnggotaDao implements CrudDao<Anggota> {

    @Override
    public List<Anggota> findAll() throws SQLException {
        return cari("");
    }

    public List<Anggota> cari(String keyword) throws SQLException {
        String sql = "SELECT * FROM anggota WHERE no_induk ILIKE ? OR nama ILIKE ? OR kontak ILIKE ? ORDER BY nama";
        List<Anggota> hasil = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            String pola = "%" + keyword + "%";
            ps.setString(1, pola);
            ps.setString(2, pola);
            ps.setString(3, pola);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(map(rs));
                }
            }
        }
        return hasil;
    }

    @Override
    public Anggota findById(int id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement("SELECT * FROM anggota WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public boolean isNoIndukDipakai(String noInduk, int kecualiId) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement("SELECT 1 FROM anggota WHERE no_induk = ? AND id <> ?")) {
            ps.setString(1, noInduk);
            ps.setInt(2, kecualiId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    @Override
    public void insert(Anggota a) throws SQLException {
        String sql = "INSERT INTO anggota (no_induk, nama, jenis, kontak) VALUES (?,?,?,?)";
        try (Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, a.getNoInduk());
            ps.setString(2, a.getNama());
            ps.setString(3, a.getJenis());
            ps.setString(4, a.getKontak());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    a.setId(rs.getInt(1));
                }
            }
        }
    }

    @Override
    public void update(Anggota a) throws SQLException {
        String sql = "UPDATE anggota SET no_induk=?, nama=?, jenis=?, kontak=? WHERE id=?";
        try (Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, a.getNoInduk());
            ps.setString(2, a.getNama());
            ps.setString(3, a.getJenis());
            ps.setString(4, a.getKontak());
            ps.setInt(5, a.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(int id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement("DELETE FROM anggota WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public boolean isDipakai(int id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement("SELECT 1 FROM peminjaman WHERE id_anggota = ? LIMIT 1")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /** Aturan 1: jumlah buku yang sedang dipinjam (belum dikembalikan) oleh anggota. */
    public int hitungBukuSedangDipinjam(Connection c, int idAnggota) throws SQLException {
        String sql = "SELECT COUNT(*) FROM detail_peminjaman d "
                + "JOIN peminjaman p ON p.id = d.id_peminjaman "
                + "WHERE p.id_anggota = ? AND d.status_item = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idAnggota);
            ps.setString(2, Konstanta.STATUS_DIPINJAM);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public int hitungBukuSedangDipinjam(int idAnggota) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection()) {
            return hitungBukuSedangDipinjam(c, idAnggota);
        }
    }

    /** Aturan 5: total denda yang belum lunas milik anggota. */
    public long totalDendaBelumLunas(Connection c, int idAnggota) throws SQLException {
        String sql = "SELECT COALESCE(SUM(pg.denda),0) FROM pengembalian pg "
                + "JOIN peminjaman p ON p.id = pg.id_peminjaman "
                + "WHERE p.id_anggota = ? AND pg.status_denda = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idAnggota);
            ps.setString(2, Konstanta.DENDA_BELUM_LUNAS);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        }
    }

    public long totalDendaBelumLunas(int idAnggota) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection()) {
            return totalDendaBelumLunas(c, idAnggota);
        }
    }

    private Anggota map(ResultSet rs) throws SQLException {
        return new Anggota(rs.getInt("id"), rs.getString("no_induk"), rs.getString("nama"),
                rs.getString("jenis"), rs.getString("kontak"));
    }
}

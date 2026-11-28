package dao;

import config.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.KategoriBuku;

public class KategoriDao implements CrudDao<KategoriBuku> {

    @Override
    public List<KategoriBuku> findAll() throws SQLException {
        return cari("");
    }

    public List<KategoriBuku> cari(String keyword) throws SQLException {
        String sql = "SELECT id, nama_kategori FROM kategori_buku WHERE nama_kategori ILIKE ? ORDER BY nama_kategori";
        List<KategoriBuku> hasil = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new KategoriBuku(rs.getInt("id"), rs.getString("nama_kategori")));
                }
            }
        }
        return hasil;
    }

    @Override
    public KategoriBuku findById(int id) throws SQLException {
        String sql = "SELECT id, nama_kategori FROM kategori_buku WHERE id = ?";
        try (Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? new KategoriBuku(rs.getInt(1), rs.getString(2)) : null;
            }
        }
    }

    public boolean isNamaDipakai(String nama, int kecualiId) throws SQLException {
        String sql = "SELECT 1 FROM kategori_buku WHERE nama_kategori ILIKE ? AND id <> ?";
        try (Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nama);
            ps.setInt(2, kecualiId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    @Override
    public void insert(KategoriBuku k) throws SQLException {
        String sql = "INSERT INTO kategori_buku (nama_kategori) VALUES (?)";
        try (Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, k.getNamaKategori());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    k.setId(rs.getInt(1));
                }
            }
        }
    }

    @Override
    public void update(KategoriBuku k) throws SQLException {
        String sql = "UPDATE kategori_buku SET nama_kategori = ? WHERE id = ?";
        try (Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, k.getNamaKategori());
            ps.setInt(2, k.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(int id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement("DELETE FROM kategori_buku WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public boolean isDipakai(int id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement("SELECT 1 FROM buku WHERE id_kategori = ? LIMIT 1")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}

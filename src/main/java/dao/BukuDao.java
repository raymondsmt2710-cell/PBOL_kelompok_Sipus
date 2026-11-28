package dao;

import config.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.Buku;

public class BukuDao implements CrudDao<Buku> {

    private static final String SELECT_DASAR =
            "SELECT b.*, k.nama_kategori FROM buku b "
            + "JOIN kategori_buku k ON k.id = b.id_kategori ";

    @Override
    public List<Buku> findAll() throws SQLException {
        return cari("");
    }

    /** Overloading (Materi 05): cari berdasarkan kata kunci saja. */
    public List<Buku> cari(String keyword) throws SQLException {
        return cari(keyword, 0);
    }

    /** Overloading: cari berdasarkan kata kunci + kategori (0 = semua kategori). */
    public List<Buku> cari(String keyword, int idKategori) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT_DASAR)
                .append("WHERE (b.kode_buku ILIKE ? OR b.judul ILIKE ? OR b.pengarang ILIKE ?) ");
        if (idKategori > 0) {
            sql.append("AND b.id_kategori = ? ");
        }
        sql.append("ORDER BY b.judul");

        List<Buku> hasil = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql.toString())) {
            String pola = "%" + (keyword == null ? "" : keyword.trim()) + "%";
            ps.setString(1, pola);
            ps.setString(2, pola);
            ps.setString(3, pola);
            if (idKategori > 0) {
                ps.setInt(4, idKategori);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(map(rs));
                }
            }
        }
        return hasil;
    }

    public List<Buku> findTersedia() throws SQLException {
        List<Buku> hasil = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(SELECT_DASAR + "WHERE b.stok_tersedia > 0 ORDER BY b.judul");
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(map(rs));
            }
        }
        return hasil;
    }

    @Override
    public Buku findById(int id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(SELECT_DASAR + "WHERE b.id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public boolean isKodeDipakai(String kode, int kecualiId) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement("SELECT 1 FROM buku WHERE kode_buku = ? AND id <> ?")) {
            ps.setString(1, kode);
            ps.setInt(2, kecualiId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    @Override
    public void insert(Buku b) throws SQLException {
        String sql = "INSERT INTO buku (kode_buku, judul, pengarang, penerbit, tahun_terbit, id_kategori, "
                + "stok_total, stok_tersedia) VALUES (?,?,?,?,?,?,?,?)";
        try (Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, b.getKodeBuku());
            ps.setString(2, b.getJudul());
            ps.setString(3, b.getPengarang());
            ps.setString(4, b.getPenerbit());
            ps.setInt(5, b.getTahunTerbit());
            ps.setInt(6, b.getIdKategori());
            ps.setInt(7, b.getStokTotal());
            ps.setInt(8, b.getStokTotal()); // buku baru: semua eksemplar tersedia
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    b.setId(rs.getInt(1));
                }
            }
        }
    }

    /**
     * Saat stok_total diubah, stok_tersedia ikut bergeser sebesar selisihnya.
     * Di PostgreSQL semua ekspresi SET memakai nilai baris SEBELUM update,
     * jadi stok_total di ekspresi stok_tersedia masih bernilai lama.
     */
    @Override
    public void update(Buku b) throws SQLException {
        String sql = "UPDATE buku SET kode_buku=?, judul=?, pengarang=?, penerbit=?, tahun_terbit=?, "
                + "id_kategori=?, stok_tersedia = stok_tersedia + (? - stok_total), stok_total=? WHERE id=?";
        try (Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, b.getKodeBuku());
            ps.setString(2, b.getJudul());
            ps.setString(3, b.getPengarang());
            ps.setString(4, b.getPenerbit());
            ps.setInt(5, b.getTahunTerbit());
            ps.setInt(6, b.getIdKategori());
            ps.setInt(7, b.getStokTotal());
            ps.setInt(8, b.getStokTotal());
            ps.setInt(9, b.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(int id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement("DELETE FROM buku WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public boolean isDipakai(int id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement("SELECT 1 FROM detail_peminjaman WHERE id_buku = ? LIMIT 1")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // ===== Operasi stok: selalu memakai Connection milik transaksi pemanggil =====

    /**
     * Aturan 2 & 6. Mengurangi stok hanya jika masih ada (atomic di level SQL).
     * @return true bila berhasil, false bila stok sudah 0.
     */
    public boolean kurangiStok(Connection c, int idBuku) throws SQLException {
        String sql = "UPDATE buku SET stok_tersedia = stok_tersedia - 1 WHERE id = ? AND stok_tersedia > 0";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idBuku);
            return ps.executeUpdate() == 1;
        }
    }

    /** Aturan 6: pengembalian menambah stok kembali. */
    public void tambahStok(Connection c, int idBuku) throws SQLException {
        String sql = "UPDATE buku SET stok_tersedia = stok_tersedia + 1 WHERE id = ? AND stok_tersedia < stok_total";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idBuku);
            ps.executeUpdate();
        }
    }

    private Buku map(ResultSet rs) throws SQLException {
        Buku b = new Buku(rs.getInt("id"), rs.getString("kode_buku"), rs.getString("judul"),
                rs.getString("pengarang"), rs.getString("penerbit"), rs.getInt("tahun_terbit"),
                rs.getInt("id_kategori"), rs.getInt("stok_total"), rs.getInt("stok_tersedia"));
        b.setNamaKategori(rs.getString("nama_kategori"));
        return b;
    }
}

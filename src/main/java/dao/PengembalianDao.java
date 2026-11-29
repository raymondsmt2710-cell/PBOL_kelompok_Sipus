
package dao;

import config.DatabaseConnection;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.Pengembalian;
import util.Konstanta;

public class PengembalianDao {

    public int insert(Connection c, Pengembalian p) throws SQLException {
        String sql = "INSERT INTO pengembalian "
                + "(id_peminjaman, id_user, tgl_kembali, jumlah_buku, "
                + "hari_terlambat, denda, status_denda, catatan_kondisi) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = c.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, p.getIdPeminjaman());
            ps.setInt(2, p.getIdUser());
            ps.setDate(3, Date.valueOf(p.getTglKembali()));
            ps.setInt(4, p.getJumlahBuku());
            ps.setInt(5, p.getHariTerlambat());
            ps.setLong(6, p.getDenda());
            ps.setString(7, p.getStatusDenda());
            ps.setString(8, p.getCatatanKondisi());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    p.setId(rs.getInt(1));
                    return p.getId();
                }
            }
        }

        throw new SQLException("Gagal mendapatkan ID pengembalian.");
    }

    public List<Pengembalian> findBelumLunas() throws SQLException {
        String sql = "SELECT pg.*, p.kode_pinjam, p.id_anggota, "
                + "a.nama AS nama_anggota, a.no_induk, u.nama AS nama_user "
                + "FROM pengembalian pg "
                + "JOIN peminjaman p ON p.id = pg.id_peminjaman "
                + "JOIN anggota a ON a.id = p.id_anggota "
                + "JOIN users u ON u.id = pg.id_user "
                + "WHERE pg.status_denda = ? "
                + "ORDER BY pg.tgl_kembali, pg.id";

        List<Pengembalian> hasil = new ArrayList<>();

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, Konstanta.DENDA_BELUM_LUNAS);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(map(rs));
                }
            }
        }

        return hasil;
    }

    public List<Pengembalian> findRiwayat() throws SQLException {
        String sql = "SELECT pg.*, p.kode_pinjam, p.id_anggota, "
                + "a.nama AS nama_anggota, a.no_induk, u.nama AS nama_user "
                + "FROM pengembalian pg "
                + "JOIN peminjaman p ON p.id = pg.id_peminjaman "
                + "JOIN anggota a ON a.id = p.id_anggota "
                + "JOIN users u ON u.id = pg.id_user "
                + "ORDER BY pg.tgl_kembali DESC, pg.id DESC";

        List<Pengembalian> hasil = new ArrayList<>();

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                hasil.add(map(rs));
            }
        }

        return hasil;
    }

    public Pengembalian lockById(Connection c, int id) throws SQLException {
        String sql = "SELECT pg.*, p.kode_pinjam, p.id_anggota, "
                + "a.nama AS nama_anggota, a.no_induk, u.nama AS nama_user "
                + "FROM pengembalian pg "
                + "JOIN peminjaman p ON p.id = pg.id_peminjaman "
                + "JOIN anggota a ON a.id = p.id_anggota "
                + "JOIN users u ON u.id = pg.id_user "
                + "WHERE pg.id = ? FOR UPDATE OF pg";

        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public boolean lunasiDenda(Connection c, int id) throws SQLException {
        String sql = "UPDATE pengembalian "
                + "SET status_denda = ? "
                + "WHERE id = ? AND status_denda = ?";

        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, Konstanta.DENDA_LUNAS);
            ps.setInt(2, id);
            ps.setString(3, Konstanta.DENDA_BELUM_LUNAS);
            return ps.executeUpdate() == 1;
        }
    }

    private Pengembalian map(ResultSet rs) throws SQLException {
        Pengembalian p = new Pengembalian();

        p.setId(rs.getInt("id"));
        p.setIdPeminjaman(rs.getInt("id_peminjaman"));
        p.setIdUser(rs.getInt("id_user"));
        p.setNamaUser(rs.getString("nama_user"));

        p.setKodePinjam(rs.getString("kode_pinjam"));
        p.setIdAnggota(rs.getInt("id_anggota"));
        p.setNamaAnggota(rs.getString("nama_anggota"));
        p.setNoInduk(rs.getString("no_induk"));

        p.setTglKembali(rs.getDate("tgl_kembali").toLocalDate());
        p.setJumlahBuku(rs.getInt("jumlah_buku"));
        p.setHariTerlambat(rs.getInt("hari_terlambat"));
        p.setDenda(rs.getLong("denda"));
        p.setStatusDenda(rs.getString("status_denda"));
        p.setCatatanKondisi(rs.getString("catatan_kondisi"));

        return p;
    }
}

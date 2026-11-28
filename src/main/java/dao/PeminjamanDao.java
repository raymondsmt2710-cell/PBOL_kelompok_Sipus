package dao;

import config.DatabaseConnection;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import model.DetailPeminjaman;
import model.Peminjaman;
import util.FormatUtil;
import util.Konstanta;

/**
 * Method yang menerima Connection dipakai di dalam transaksi database
 * (commit/rollback dikendalikan oleh PeminjamanService / PengembalianService).
 */
public class PeminjamanDao {

    private static final String SELECT_HEADER =
            "SELECT p.*, a.nama AS nama_anggota, a.no_induk, u.nama AS nama_user, "
            + "(SELECT COUNT(*) FROM detail_peminjaman d WHERE d.id_peminjaman = p.id) AS jumlah_buku, "
            + "(SELECT COUNT(*) FROM detail_peminjaman d WHERE d.id_peminjaman = p.id "
            + "AND d.status_item = 'DIPINJAM') AS jumlah_aktif "
            + "FROM peminjaman p "
            + "JOIN anggota a ON a.id = p.id_anggota "
            + "JOIN users u ON u.id = p.id_user ";

    /** Membuat kode PJ-yyyyMMdd-NNN berdasarkan jumlah transaksi pada tanggal tsb. */
    public String generateKode(Connection c, LocalDate tanggal) throws SQLException {
        String prefix = FormatUtil.kodeTransaksi("PJ", tanggal, 0);
        prefix = prefix.substring(0, prefix.length() - 3); // "PJ-20261122-"
        String sql = "SELECT COALESCE(MAX(CAST(SUBSTR(kode_pinjam, ?) AS INTEGER)), 0) "
                + "FROM peminjaman WHERE kode_pinjam LIKE ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, prefix.length() + 1);
            ps.setString(2, prefix + "%");
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return FormatUtil.kodeTransaksi("PJ", tanggal, rs.getInt(1) + 1);
            }
        }
    }

    public int insertHeader(Connection c, Peminjaman p) throws SQLException {
        String sql = "INSERT INTO peminjaman (kode_pinjam, id_anggota, id_user, tgl_pinjam, "
                + "tgl_rencana_kembali, status) VALUES (?,?,?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getKodePinjam());
            ps.setInt(2, p.getIdAnggota());
            ps.setInt(3, p.getIdUser());
            ps.setDate(4, Date.valueOf(p.getTglPinjam()));
            ps.setDate(5, Date.valueOf(p.getTglRencanaKembali()));
            ps.setString(6, p.getStatus());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                p.setId(rs.getInt(1));
                return p.getId();
            }
        }
    }

    public void insertDetail(Connection c, DetailPeminjaman d) throws SQLException {
        String sql = "INSERT INTO detail_peminjaman (id_peminjaman, id_buku, kondisi_saat_pinjam) VALUES (?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, d.getIdPeminjaman());
            ps.setInt(2, d.getIdBuku());
            ps.setString(3, d.getKondisiSaatPinjam());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    d.setId(rs.getInt(1));
                }
            }
        }
    }

    /** Mengunci baris peminjaman agar tidak diproses dua petugas sekaligus. */
    public String lockStatus(Connection c, int idPeminjaman) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT status FROM peminjaman WHERE id = ? FOR UPDATE")) {
            ps.setInt(1, idPeminjaman);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        }
    }

    public void updateStatus(Connection c, int idPeminjaman, String status) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("UPDATE peminjaman SET status = ? WHERE id = ?")) {
            ps.setString(1, status);
            ps.setInt(2, idPeminjaman);
            ps.executeUpdate();
        }
    }

    /**
     * Pengembalian sebagian: menandai satu buku sebagai DIKEMBALIKAN.
     * Kondisi status_item = DIPINJAM mencegah buku yang sama diproses dua kali.
     *
     * @return false jika buku itu sudah dikembalikan sebelumnya
     */
    public boolean tandaiKembali(Connection c, int idDetail, int idPengembalian, LocalDate tglKembali)
            throws SQLException {
        String sql = "UPDATE detail_peminjaman SET status_item = ?, tgl_kembali = ?, id_pengembalian = ? "
                + "WHERE id = ? AND status_item = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, Konstanta.STATUS_DIKEMBALIKAN);
            ps.setDate(2, Date.valueOf(tglKembali));
            ps.setInt(3, idPengembalian);
            ps.setInt(4, idDetail);
            ps.setString(5, Konstanta.STATUS_DIPINJAM);
            return ps.executeUpdate() == 1;
        }
    }

    /** Jumlah buku dalam peminjaman ini yang belum dikembalikan. */
    public int hitungDetailAktif(Connection c, int idPeminjaman) throws SQLException {
        String sql = "SELECT COUNT(*) FROM detail_peminjaman WHERE id_peminjaman = ? AND status_item = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idPeminjaman);
            ps.setString(2, Konstanta.STATUS_DIPINJAM);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public List<Peminjaman> findAktif() throws SQLException {
        String sql = SELECT_HEADER + "WHERE p.status = ? ORDER BY p.tgl_rencana_kembali, p.kode_pinjam";
        List<Peminjaman> hasil = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, Konstanta.STATUS_DIPINJAM);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(map(rs));
                }
            }
        }
        return hasil;
    }

    public List<DetailPeminjaman> findDetail(int idPeminjaman) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection()) {
            return findDetail(c, idPeminjaman);
        }
    }

    public List<DetailPeminjaman> findDetail(Connection c, int idPeminjaman) throws SQLException {
        String sql = "SELECT d.*, b.kode_buku, b.judul FROM detail_peminjaman d "
                + "JOIN buku b ON b.id = d.id_buku WHERE d.id_peminjaman = ? "
                + "ORDER BY CASE d.status_item WHEN 'DIPINJAM' THEN 0 ELSE 1 END, b.judul";
        List<DetailPeminjaman> hasil = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idPeminjaman);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Date kembali = rs.getDate("tgl_kembali");
                    hasil.add(new DetailPeminjaman(rs.getInt("id"), rs.getInt("id_peminjaman"),
                            rs.getInt("id_buku"), rs.getString("kode_buku"), rs.getString("judul"),
                            rs.getString("kondisi_saat_pinjam"), rs.getString("status_item"),
                            kembali == null ? null : kembali.toLocalDate()));
                }
            }
        }
        return hasil;
    }

    private Peminjaman map(ResultSet rs) throws SQLException {
        Peminjaman p = new Peminjaman(rs.getInt("id"), rs.getString("kode_pinjam"),
                rs.getInt("id_anggota"), rs.getInt("id_user"),
                rs.getDate("tgl_pinjam").toLocalDate(),
                rs.getDate("tgl_rencana_kembali").toLocalDate(),
                rs.getString("status"));
        p.setNamaAnggota(rs.getString("nama_anggota"));
        p.setNoInduk(rs.getString("no_induk"));
        p.setNamaUser(rs.getString("nama_user"));
        p.setJumlahBuku(rs.getInt("jumlah_buku"));
        p.setJumlahBukuAktif(rs.getInt("jumlah_aktif"));
        return p;
    }
}

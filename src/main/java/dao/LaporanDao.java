package dao;

import config.DatabaseConnection;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import util.FormatUtil;
import util.Konstanta;

/**
 * Query baca-saja untuk Dashboard dan Laporan (JOIN antartabel, Materi 07).
 * Setiap baris laporan dikembalikan sebagai String[] agar langsung bisa
 * ditampilkan di JTable dan diekspor.
 */
public class LaporanDao {

    // ======================= DASHBOARD =======================

    public Map<String, Long> ringkasanDashboard() throws SQLException {
        Map<String, Long> m = new LinkedHashMap<>();
        try (Connection c = DatabaseConnection.getConnection()) {
            m.put("judul", angka(c, "SELECT COUNT(*) FROM buku"));
            m.put("eksemplar", angka(c, "SELECT COALESCE(SUM(stok_total),0) FROM buku"));
            m.put("dipinjam", angka(c, "SELECT COUNT(*) FROM detail_peminjaman WHERE status_item = 'DIPINJAM'"));
            m.put("terlambat", angka(c, "SELECT COUNT(DISTINCT id_anggota) FROM peminjaman "
                    + "WHERE status = 'DIPINJAM' AND tgl_rencana_kembali < CURRENT_DATE"));
            m.put("denda", angka(c, "SELECT COALESCE(SUM(denda),0) FROM pengembalian WHERE status_denda = 'BELUM_LUNAS'"));
            m.put("anggota", angka(c, "SELECT COUNT(*) FROM anggota"));
        }
        return m;
    }

    /** Top-N buku terpopuler sepanjang waktu untuk grafik dashboard. */
    public Map<String, Integer> bukuTerpopuler(int batas) throws SQLException {
        String sql = "SELECT b.judul, COUNT(*) AS jml FROM detail_peminjaman d "
                + "JOIN buku b ON b.id = d.id_buku GROUP BY b.id, b.judul ORDER BY jml DESC, b.judul LIMIT ?";
        Map<String, Integer> hasil = new LinkedHashMap<>();
        try (Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, batas);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.put(rs.getString(1), rs.getInt(2));
                }
            }
        }
        return hasil;
    }

    /**
     * Total denda yang tercatat per tanggal pengembalian selama {@code jumlahHari} terakhir
     * (termasuk hari ini). Hari tanpa denda tetap muncul dengan nilai 0 agar grafik utuh.
     */
    public Map<LocalDate, Integer> dendaHarian(int jumlahHari) throws SQLException {
        LocalDate awal = LocalDate.now().minusDays(jumlahHari - 1L);
        Map<LocalDate, Integer> hasil = new LinkedHashMap<>();
        for (int i = 0; i < jumlahHari; i++) {
            hasil.put(awal.plusDays(i), 0);
        }
        String sql = "SELECT tgl_kembali, SUM(denda) FROM pengembalian "
                + "WHERE tgl_kembali >= ? GROUP BY tgl_kembali";
        try (Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(awal));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.put(rs.getDate(1).toLocalDate(), rs.getInt(2));
                }
            }
        }
        return hasil;
    }

    // ======================= LAPORAN =======================

    public List<String[]> bukuTerpopuler(LocalDate dari, LocalDate sampai, int idKategori) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT b.kode_buku, b.judul, b.pengarang, k.nama_kategori, COUNT(*) AS jml "
                + "FROM detail_peminjaman d "
                + "JOIN peminjaman p ON p.id = d.id_peminjaman "
                + "JOIN buku b ON b.id = d.id_buku "
                + "JOIN kategori_buku k ON k.id = b.id_kategori "
                + "WHERE p.tgl_pinjam BETWEEN ? AND ? ");
        if (idKategori > 0) {
            sql.append("AND b.id_kategori = ? ");
        }
        sql.append("GROUP BY b.id, b.kode_buku, b.judul, b.pengarang, k.nama_kategori ORDER BY jml DESC, b.judul");

        List<String[]> rows = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql.toString())) {
            ps.setDate(1, Date.valueOf(dari));
            ps.setDate(2, Date.valueOf(sampai));
            if (idKategori > 0) {
                ps.setInt(3, idKategori);
            }
            try (ResultSet rs = ps.executeQuery()) {
                int no = 1;
                while (rs.next()) {
                    rows.add(new String[]{String.valueOf(no++), rs.getString(1), rs.getString(2),
                        rs.getString(3), rs.getString(4), rs.getString(5)});
                }
            }
        }
        return rows;
    }

    public List<String[]> peminjaman(LocalDate dari, LocalDate sampai, String status) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT p.kode_pinjam, p.tgl_pinjam, p.tgl_rencana_kembali, a.no_induk, a.nama, "
                + "(SELECT COUNT(*) FROM detail_peminjaman d WHERE d.id_peminjaman = p.id) AS jml, "
                + "p.status, u.nama AS petugas, "
                // tanggal kembali = pengembalian terakhir, hanya bila semua buku sudah kembali
                + "(SELECT MAX(pg.tgl_kembali) FROM pengembalian pg WHERE pg.id_peminjaman = p.id "
                + "AND p.status = 'DIKEMBALIKAN') AS tgl_kembali "
                + "FROM peminjaman p "
                + "JOIN anggota a ON a.id = p.id_anggota "
                + "JOIN users u ON u.id = p.id_user "
                + "WHERE p.tgl_pinjam BETWEEN ? AND ? ");
        if (status != null) {
            sql.append("AND p.status = ? ");
        }
        sql.append("ORDER BY p.tgl_pinjam DESC, p.kode_pinjam DESC");

        List<String[]> rows = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql.toString())) {
            ps.setDate(1, Date.valueOf(dari));
            ps.setDate(2, Date.valueOf(sampai));
            if (status != null) {
                ps.setString(3, status);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Date kembali = rs.getDate("tgl_kembali");
                    rows.add(new String[]{
                        rs.getString("kode_pinjam"),
                        FormatUtil.tanggal(rs.getDate("tgl_pinjam").toLocalDate()),
                        FormatUtil.tanggal(rs.getDate("tgl_rencana_kembali").toLocalDate()),
                        kembali == null ? "-" : FormatUtil.tanggal(kembali.toLocalDate()),
                        rs.getString("no_induk") + " - " + rs.getString("nama"),
                        rs.getString("jml"),
                        rs.getString("status"),
                        rs.getString("petugas")});
                }
            }
        }
        return rows;
    }

    public List<String[]> anggotaTerlambat() throws SQLException {
        String sql = "SELECT a.no_induk, a.nama, a.jenis, a.kontak, p.kode_pinjam, p.tgl_rencana_kembali, "
                + "(CURRENT_DATE - p.tgl_rencana_kembali) AS hari, "
                + "(SELECT COUNT(*) FROM detail_peminjaman d WHERE d.id_peminjaman = p.id "
                + "AND d.status_item = 'DIPINJAM') AS jml "
                + "FROM peminjaman p JOIN anggota a ON a.id = p.id_anggota "
                + "WHERE p.status = 'DIPINJAM' AND p.tgl_rencana_kembali < CURRENT_DATE "
                + "ORDER BY hari DESC";
        List<String[]> rows = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int hari = rs.getInt("hari");
                rows.add(new String[]{
                    rs.getString("no_induk"), rs.getString("nama"), rs.getString("jenis"),
                    rs.getString("kontak"), rs.getString("kode_pinjam"),
                    FormatUtil.tanggal(rs.getDate("tgl_rencana_kembali").toLocalDate()),
                    rs.getString("jml"), String.valueOf(hari),
                    FormatUtil.rupiah(FormatUtil.hitungDenda(hari, rs.getInt("jml")))});
            }
        }
        return rows;
    }

    public List<String[]> rekapDenda(LocalDate dari, LocalDate sampai, String statusDenda) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT p.kode_pinjam, a.no_induk, a.nama, p.tgl_rencana_kembali, pg.tgl_kembali, "
                + "pg.hari_terlambat, pg.denda, pg.status_denda "
                + "FROM pengembalian pg "
                + "JOIN peminjaman p ON p.id = pg.id_peminjaman "
                + "JOIN anggota a ON a.id = p.id_anggota "
                + "WHERE pg.denda > 0 AND pg.tgl_kembali BETWEEN ? AND ? ");
        if (statusDenda != null) {
            sql.append("AND pg.status_denda = ? ");
        }
        sql.append("ORDER BY pg.tgl_kembali DESC");

        List<String[]> rows = new ArrayList<>();
        long total = 0;
        try (Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql.toString())) {
            ps.setDate(1, Date.valueOf(dari));
            ps.setDate(2, Date.valueOf(sampai));
            if (statusDenda != null) {
                ps.setString(3, statusDenda);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    long denda = rs.getLong("denda");
                    total += denda;
                    rows.add(new String[]{
                        rs.getString("kode_pinjam"),
                        rs.getString("no_induk") + " - " + rs.getString("nama"),
                        FormatUtil.tanggal(rs.getDate("tgl_rencana_kembali").toLocalDate()),
                        FormatUtil.tanggal(rs.getDate("tgl_kembali").toLocalDate()),
                        rs.getString("hari_terlambat"),
                        FormatUtil.rupiah(denda),
                        rs.getString("status_denda")});
                }
            }
        }
        if (!rows.isEmpty()) {
            rows.add(new String[]{"TOTAL", "", "", "", "", FormatUtil.rupiah(total), ""});
        }
        return rows;
    }

    private long angka(Connection c, String sql) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getLong(1);
        }
    }

    /** Dipakai untuk menampilkan nilai konstanta tarif di header laporan. */
    public static String keteranganTarif() {
        return "Tarif denda " + FormatUtil.rupiah(Konstanta.TARIF_DENDA_PER_HARI) + " per buku per hari";
    }
}

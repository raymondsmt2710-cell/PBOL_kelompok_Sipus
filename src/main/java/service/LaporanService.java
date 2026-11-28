package service;

import dao.LaporanDao;
import dao.LogDao;
import exception.ValidasiException;
import export.LaporanExporter;
import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import model.LogAktivitas;
import util.FormatUtil;
import util.Konstanta;

public class LaporanService {

    /** Jenis laporan beserta header kolomnya (String[] untuk JTable, Materi 03). */
    public enum JenisLaporan {
        BUKU_TERPOPULER("Buku Terpopuler",
                new String[]{"No", "Kode", "Judul", "Pengarang", "Kategori", "Jumlah Dipinjam"}),
        PEMINJAMAN("Riwayat Peminjaman",
                new String[]{"Kode", "Tgl Pinjam", "Rencana Kembali", "Tgl Kembali", "Anggota", "Jml Buku", "Status", "Petugas"}),
        ANGGOTA_TERLAMBAT("Anggota Terlambat",
                new String[]{"No Induk", "Nama", "Jenis", "Kontak", "Kode Pinjam", "Rencana Kembali", "Buku Belum Kembali", "Hari Terlambat", "Estimasi Denda"}),
        REKAP_DENDA("Rekap Denda",
                new String[]{"Kode Pinjam", "Anggota", "Rencana Kembali", "Tgl Kembali", "Hari Terlambat", "Denda", "Status"});

        private final String label;
        private final String[] header;

        JenisLaporan(String label, String[] header) {
            this.label = label;
            this.header = header;
        }

        public String[] getHeader() {
            return header.clone();
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private final LaporanDao dao = new LaporanDao();
    private final LogDao logDao = new LogDao();

    public Map<String, Long> ringkasanDashboard() throws SQLException {
        return dao.ringkasanDashboard();
    }

    public Map<String, Integer> bukuTerpopulerDashboard(int batas) throws SQLException {
        return dao.bukuTerpopuler(batas);
    }

    /** Grafik dashboard: denda tercatat per hari, label tanggal sudah diformat ("27 Nov"). */
    public Map<String, Integer> dendaHarianDashboard() throws SQLException {
        Map<String, Integer> hasil = new LinkedHashMap<>();
        for (Map.Entry<LocalDate, Integer> e : dao.dendaHarian(Konstanta.HARI_GRAFIK_DENDA).entrySet()) {
            String label = FormatUtil.tanggalPendek(e.getKey());
            hasil.put(e.getKey().equals(LocalDate.now()) ? label + " (hari ini)" : label, e.getValue());
        }
        return hasil;
    }

    /**
     * @param status filter status (peminjaman: DIPINJAM/DIKEMBALIKAN, denda: LUNAS/BELUM_LUNAS), null = semua
     */
    public List<String[]> tampilkan(JenisLaporan jenis, LocalDate dari, LocalDate sampai,
            int idKategori, String status) throws ValidasiException, SQLException {
        AuthService.wajibAdmin();
        if (dari == null || sampai == null || dari.isAfter(sampai)) {
            throw new ValidasiException("Rentang tanggal tidak valid (tanggal awal harus <= tanggal akhir).");
        }
        switch (jenis) {
            case BUKU_TERPOPULER:
                return dao.bukuTerpopuler(dari, sampai, idKategori);
            case PEMINJAMAN:
                return dao.peminjaman(dari, sampai, status);
            case ANGGOTA_TERLAMBAT:
                return dao.anggotaTerlambat();
            case REKAP_DENDA:
                return dao.rekapDenda(dari, sampai, status);
            default:
                throw new ValidasiException("Jenis laporan tidak dikenal.");
        }
    }

    /** Polymorphism: exporter bisa CsvExporter atau TxtExporter, pemanggilannya sama. */
    public File ekspor(LaporanExporter exporter, JenisLaporan jenis, String keterangan,
            List<String[]> rows, File tujuan) throws ValidasiException, IOException {
        AuthService.wajibAdmin();
        if (rows == null || rows.isEmpty()) {
            throw new ValidasiException("Tidak ada data untuk diekspor. Klik Tampilkan dulu.");
        }
        String nama = tujuan.getName().toLowerCase();
        if (!nama.endsWith(exporter.getEkstensi())) {
            tujuan = new File(tujuan.getParentFile(), tujuan.getName() + exporter.getEkstensi());
        }
        exporter.ekspor(jenis.toString(), keterangan, jenis.getHeader(), rows, tujuan);
        AuthService.log(logDao, Konstanta.LOG_EKSPOR, jenis + " -> " + tujuan.getName());
        return tujuan;
    }

    public List<LogAktivitas> getLog(int batas) throws ValidasiException, SQLException {
        AuthService.wajibAdmin();
        return logDao.findTerbaru(batas);
    }
}

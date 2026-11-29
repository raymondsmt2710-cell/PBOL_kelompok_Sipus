import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.Map;
import config.DatabaseConnection;
import dao.LaporanDao;
import model.KategoriBuku;
import service.LaporanService;
import service.LaporanService.JenisLaporan;

/**
 * Tes regresi bagian Frontend/Laporan: memastikan data yang dipakai panel
 * Laporan, Dashboard, dan Log benar-benar sampai ke tampilan.
 *
 * Hanya memeriksa READ (tidak mengubah data), jadi aman dijalankan pada data seed.
 */
public class TesLaporanFrontend {

    private static int lulus = 0;
    private static int gagal = 0;

    static void cek(String nama, boolean kondisi) {
        if (kondisi) {
            lulus++;
            System.out.println("  [LULUS] " + nama);
        } else {
            gagal++;
            System.out.println("  [GAGAL] " + nama);
        }
    }

    public static void main(String[] args) throws Exception {
        new service.AuthService().login("admin", "admin123");
        LaporanService ls = new LaporanService();
        LocalDate dari = LocalDate.now().minusDays(90);
        LocalDate sampai = LocalDate.now();

        // ---- Dashboard: 7 titik grafik denda, hari ini di akhir ----
        System.out.println("== Dashboard ==");
        Map<String, Integer> grafik = ls.dendaHarianDashboard();
        cek("grafik denda tepat 7 titik", grafik.size() == 7);
        String terakhir = grafik.keySet().stream().reduce((a, b) -> b).orElse("");
        cek("titik terakhir = hari ini", terakhir.endsWith("(hari ini)"));

        Map<String, Long> ringkasan = ls.ringkasanDashboard();
        cek("ringkasan dashboard berisi total judul buku", ringkasan.containsKey("judul"));
        cek("ringkasan dashboard berisi denda belum lunas", ringkasan.containsKey("denda"));

        // ---- Laporan: tanggal kembali harus tampil walau baru dikembalikan sebagian ----
        System.out.println("== Panel Laporan ==");
        var baris = ls.tampilkan(JenisLaporan.PEMINJAMAN, dari, sampai, 0, null);
        cek("laporan peminjaman tidak kosong", !baris.isEmpty());

        String tglSebagian = baris.stream()
                .filter(r -> r[0].equals("PJ-SEED-011"))
                .map(r -> r[3]).findFirst().orElse(null);
        cek("PJ-SEED-011 (kembali sebagian) tetap muncul di laporan", tglSebagian != null);

        // Header kolom harus cocok dengan jumlah kolom tiap baris (JTable tidak boleh meleset).
        for (JenisLaporan j : JenisLaporan.values()) {
            String[] header = j.getHeader();
            var rows = ls.tampilkan(j, dari, sampai, 0, null);
            boolean cocok = rows.stream().allMatch(r -> r.length == header.length);
            cek("header " + header.length + " kolom cocok untuk " + j, cocok);
        }

        // ---- Dropdown kategori di panel Laporan ----
        System.out.println("== Dropdown kategori ==");
        var kategori = new service.KategoriService().getAll();
        cek("daftar kategori terisi untuk dropdown", !kategori.isEmpty());
        cek("kategori punya nama untuk ditampilkan",
                kategori.stream().allMatch((KategoriBuku k) ->
                        k.getNamaKategori() != null && !k.getNamaKategori().isBlank()));

        // ---- Log aktivitas: panel Log membaca batas baris ----
        System.out.println("== Panel Log ==");
        var log = ls.getLog(500);
        cek("log aktivitas terbaca untuk panel Log", !log.isEmpty());
        cek("log terbaru di atas (id menurun)", log.size() < 2
                || log.get(0).getId() >= log.get(log.size() - 1).getId());

        System.out.println();
        System.out.println("HASIL: " + lulus + " lulus, " + gagal + " gagal");
        System.exit(gagal == 0 ? 0 : 1);
    }
}

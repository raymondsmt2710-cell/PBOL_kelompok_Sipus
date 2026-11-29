import config.DatabaseConnection;
import dao.BukuDao;
import exception.BukuTidakTersediaException;
import exception.ValidasiException;
import export.CsvExporter;
import export.StrukPeminjaman;
import export.TxtExporter;
import java.io.File;
import java.nio.file.Files;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import model.*;
import service.*;
import service.LaporanService.JenisLaporan;
import util.FormatUtil;
import util.PasswordUtil;

public class IntegrationTest {

    private static int lulus = 0;
    private static int gagal = 0;

    interface Aksi {
        void jalankan() throws Exception;
    }

    static void cek(String nama, boolean kondisi) {
        if (kondisi) {
            lulus++;
            System.out.println("  [LULUS] " + nama);
        } else {
            gagal++;
            System.out.println("  [GAGAL] " + nama);
        }
    }

    static void harusGagal(String nama, Class<? extends Exception> jenis, Aksi aksi) {
        try {
            aksi.jalankan();
            cek(nama + " (seharusnya ditolak)", false);
        } catch (Exception e) {
            boolean cocok = jenis.isInstance(e);
            cek(nama + " -> " + e.getClass().getSimpleName() + ": " + e.getMessage(), cocok);
        }
    }

    static long angka(String sql) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
                Statement s = c.createStatement(); ResultSet rs = s.executeQuery(sql)) {
            rs.next();
            return rs.getLong(1);
        }
    }

    static Anggota anggota(int id) throws SQLException {
        return new AnggotaService().getAll().stream().filter(a -> a.getId() == id).findFirst().orElseThrow();
    }

    static Buku buku(int id) throws SQLException {
        return new BukuDao().findById(id);
    }

    public static void main(String[] args) throws Exception {
        AuthService auth = new AuthService();

        System.out.println("== Util ==");
        String h = PasswordUtil.hash("rahasia");
        cek("PBKDF2 verifikasi benar", PasswordUtil.verifikasi("rahasia", h));
        cek("PBKDF2 verifikasi salah ditolak", !PasswordUtil.verifikasi("Rahasia", h));
        cek("Hash berbeda tiap kali (salt)", !h.equals(PasswordUtil.hash("rahasia")));
        cek("Kode transaksi PJ-20261122-001",
                FormatUtil.kodeTransaksi("PJ", LocalDate.of(2026, 11, 22), 1).equals("PJ-20261122-001"));
        cek("Denda 4 hari = 4000", FormatUtil.hitungDenda(
                FormatUtil.hariTerlambat(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 5))) == 4000);
        cek("Denda 4 hari x 3 buku = 12000 (overloading hitungDenda)", FormatUtil.hitungDenda(4, 3) == 12000);
        cek("Tidak terlambat = 0", FormatUtil.hariTerlambat(LocalDate.of(2026, 11, 5), LocalDate.of(2026, 11, 1)) == 0);

        System.out.println("== Autentikasi & polymorphism ==");
        harusGagal("Login password salah", ValidasiException.class, () -> auth.login("admin", "salah"));
        harusGagal("Login kosong", ValidasiException.class, () -> auth.login("", ""));
        User petugas = auth.login("petugas", "petugas123");
        cek("Login petugas -> objek Petugas", petugas instanceof Petugas);
        cek("Menu Petugas = 5", petugas.getMenuDiizinkan().size() == 5);
        harusGagal("Petugas hapus buku (aturan 8)", ValidasiException.class, () -> new BukuService().hapus(15));
        harusGagal("Petugas tambah kategori (aturan 8)", ValidasiException.class,
                () -> new KategoriService().simpan(new KategoriBuku("Coba")));
        harusGagal("Petugas buka laporan", ValidasiException.class,
                () -> new LaporanService().tampilkan(JenisLaporan.PEMINJAMAN, LocalDate.now(), LocalDate.now(), 0, null));

        User admin = auth.login("admin", "admin123");
        cek("Login admin -> objek Admin", admin instanceof Admin);
        cek("Menu Admin = 9", admin.getMenuDiizinkan().size() == 9);

        System.out.println("== Master data ==");
        KategoriService ks = new KategoriService();
        harusGagal("Hapus kategori yang dipakai (aturan 7)", ValidasiException.class, () -> ks.hapus(1));
        harusGagal("Kategori duplikat", ValidasiException.class, () -> ks.simpan(new KategoriBuku("Fiksi")));
        KategoriBuku baru = new KategoriBuku("Kategori Uji");
        ks.simpan(baru);
        cek("Tambah kategori dapat id", baru.getId() > 0);
        ks.hapus(baru.getId());
        cek("Hapus kategori tak terpakai", ks.cari("Kategori Uji").isEmpty());

        BukuService bs = new BukuService();
        cek("cari(keyword) overload", bs.cari("java").size() == 1);
        cek("cari(keyword, idKategori) overload", bs.cari("", 5).size() == 3);
        harusGagal("Kode buku duplikat", ValidasiException.class,
                () -> bs.simpan(new Buku("BK-001", "X", "Y", "Z", 2020, 1, 1)));
        harusGagal("Tahun terbit masa depan", ValidasiException.class,
                () -> bs.simpan(new Buku("BK-099", "X", "Y", "Z", 2999, 1, 1)));
        Buku bk = buku(1);
        bk.setStokTotal(1);
        harusGagal("Stok total < sedang dipinjam", ValidasiException.class, () -> bs.simpan(bk));
        bk.setStokTotal(7);
        bs.simpan(bk);
        cek("Ubah stok total 5->7, tersedia 3->5", buku(1).getStokTersedia() == 5);
        bk.setStokTotal(5);
        bs.simpan(bk);

        AnggotaService as = new AnggotaService();
        harusGagal("Hapus anggota yang punya riwayat (aturan 7)", ValidasiException.class, () -> as.hapus(1));
        harusGagal("No induk duplikat", ValidasiException.class,
                () -> as.simpan(new Anggota("2324001", "Dobel", "SISWA", "")));

        System.out.println("== Peminjaman ==");
        PeminjamanService ps = new PeminjamanService();
        List<DetailPeminjaman> k1 = new ArrayList<>(List.of(new DetailPeminjaman(buku(2), "Baik")));
        harusGagal("Anggota punya denda belum lunas (aturan 5)", ValidasiException.class,
                () -> ps.simpan(anggota(5), k1, 7));
        harusGagal("Anggota sudah 3 buku aktif (aturan 1)", ValidasiException.class,
                () -> ps.simpan(anggota(11), k1, 7));
        harusGagal("Lama pinjam 8 hari (aturan 3)", ValidasiException.class,
                () -> ps.simpan(anggota(12), k1, 8));
        harusGagal("Buku stok 0 (aturan 2)", BukuTidakTersediaException.class,
                () -> ps.simpan(anggota(12), List.of(new DetailPeminjaman(buku(14), "Baik")), 7));

        long headerSebelum = angka("SELECT COUNT(*) FROM peminjaman");
        int stokB6 = buku(6).getStokTersedia();
        harusGagal("Keranjang [stok ada, stok habis] -> rollback", BukuTidakTersediaException.class,
                () -> ps.simpan(anggota(3), List.of(new DetailPeminjaman(buku(6), "Baik"),
                        new DetailPeminjaman(buku(14), "Baik")), 7));
        cek("Rollback: header tidak tersimpan", angka("SELECT COUNT(*) FROM peminjaman") == headerSebelum);
        cek("Rollback: stok buku 6 tidak berkurang", buku(6).getStokTersedia() == stokB6);

        int stokB2 = buku(2).getStokTersedia();
        int stokB5 = buku(5).getStokTersedia();
        Peminjaman p = ps.simpan(anggota(12), List.of(new DetailPeminjaman(buku(2), "Baik"),
                new DetailPeminjaman(buku(5), "Cukup")), 7);
        cek("Peminjaman tersimpan, kode " + p.getKodePinjam(),
                p.getKodePinjam().matches("PJ-\\d{8}-\\d{3}") && p.getId() > 0);
        cek("Stok berkurang (aturan 6)", buku(2).getStokTersedia() == stokB2 - 1 && buku(5).getStokTersedia() == stokB5 - 1);
        cek("Rencana kembali = hari ini + 7", p.getTglRencanaKembali().equals(LocalDate.now().plusDays(7)));
        Peminjaman p2 = ps.simpan(anggota(12), List.of(new DetailPeminjaman(buku(3), "Baik")), 3);
        cek("Kode berurutan " + p2.getKodePinjam(),
                Integer.parseInt(p2.getKodePinjam().substring(12)) == Integer.parseInt(p.getKodePinjam().substring(12)) + 1);
        harusGagal("Anggota 12 kini 3 buku, tambah 1 lagi", ValidasiException.class,
                () -> ps.simpan(anggota(12), List.of(new DetailPeminjaman(buku(4), "Baik")), 7));
        File struk = StrukPeminjaman.tulis(p);
        cek("Struk .txt dibuat", struk.exists() && Files.readString(struk.toPath()).contains(p.getKodePinjam()));

        System.out.println("== Pengembalian & denda ==");
        PengembalianService pgs = new PengembalianService();
        Peminjaman aktifP = pgs.getPeminjamanAktif().stream().filter(x -> x.getId() == p.getId()).findFirst().orElseThrow();
        harusGagal("Peminjaman tidak dikenal", ValidasiException.class,
                () -> pgs.kembalikan(999999, List.of(new DetailPeminjaman(buku(2), "Baik")), ""));
        harusGagal("ID detail buku tidak valid", ValidasiException.class,
                () -> pgs.kembalikan(aktifP.getId(),
                        List.of(new DetailPeminjaman(buku(4), "Baik")), ""));

        System.out.println("== Pengembalian sebagian ==");
        cek("Seed: PJ-SEED-011 sudah kembali 1 dari 2 buku", pgs.getPeminjamanAktif().stream()
                .anyMatch(x -> x.getKodePinjam().equals("PJ-SEED-011") && x.getJumlahBukuAktif() == 1 && x.getJumlahBuku() == 2));
        harusGagal("Proses tanpa memilih buku", ValidasiException.class,
                () -> pgs.kembalikan(aktifP.getId(), List.of(), ""));
        DetailPeminjaman dB2 = pgs.getDetail(p.getId()).stream()
                .filter(d -> d.getIdBuku() == 2).findFirst().orElseThrow();
        Pengembalian rs1 = pgs.kembalikan(aktifP.getId(), List.of(dB2), "Baik");
        cek("Sebagian: 1 buku dicatat, denda 0", rs1.getJumlahBuku() == 1 && rs1.getDenda() == 0);
        cek("Sebagian: stok buku 2 kembali, buku 5 belum",
                buku(2).getStokTersedia() == stokB2 && buku(5).getStokTersedia() == stokB5 - 1);
        Peminjaman masihAktif = pgs.getPeminjamanAktif().stream()
                .filter(x -> x.getId() == p.getId()).findFirst().orElse(null);
        cek("Sebagian: peminjaman tetap DIPINJAM, sisa 1 dari 2 buku",
                masihAktif != null && masihAktif.getJumlahBukuAktif() == 1 && masihAktif.getJumlahBuku() == 2);
        cek("Sebagian: kuota anggota 12 kini 2 buku (aturan 1 dihitung per buku)", angka(
                "SELECT COUNT(*) FROM detail_peminjaman d JOIN peminjaman p ON p.id = d.id_peminjaman "
                + "WHERE p.id_anggota = 12 AND d.status_item = 'DIPINJAM'") == 2);
        harusGagal("Buku yang sama dikembalikan dua kali", ValidasiException.class,
                () -> pgs.kembalikan(aktifP.getId(), List.of(dB2), ""));
        DetailPeminjaman dB5 = pgs.getDetail(aktifP.getId()).stream()
                .filter(d -> d.getIdBuku() == 5).findFirst().orElseThrow();
        Pengembalian r1 = pgs.kembalikan(masihAktif.getId(), List.of(dB5), "Baik");
        cek("Sisa 1 buku dikembalikan: denda 0, TIDAK_ADA",
                r1.getJumlahBuku() == 1 && r1.getDenda() == 0 && "TIDAK_ADA".equals(r1.getStatusDenda()));
        cek("Stok kembali (aturan 6)", buku(2).getStokTersedia() == stokB2 && buku(5).getStokTersedia() == stokB5);
        cek("Semua buku kembali -> status DIKEMBALIKAN", angka(
                "SELECT COUNT(*) FROM peminjaman WHERE status = 'DIKEMBALIKAN' AND id = " + p.getId()) == 1);
        cek("Satu peminjaman tercatat di 2 baris pengembalian", angka(
                "SELECT COUNT(*) FROM pengembalian WHERE id_peminjaman = " + p.getId()) == 2);
        harusGagal("Proses dua kali", ValidasiException.class,
                () -> pgs.kembalikan(aktifP.getId(), List.of(dB5), ""));

        Peminjaman telat = pgs.getPeminjamanAktif().stream()
                .filter(x -> x.getKodePinjam().equals("PJ-SEED-007")).findFirst().orElseThrow();
        cek("Polymorphism hitungDenda() Peminjaman (estimasi 2 buku x 5 hari) = 10000",
                telat.hitungDenda() == 10000 && telat.isTerlambat());
        List<DetailPeminjaman> detailTelat = pgs.getDetail(telat.getId()).stream()
                .filter(DetailPeminjaman::isDipinjam).collect(java.util.stream.Collectors.toList());
        Pengembalian r2 = pgs.kembalikan(telat.getId(), detailTelat, "Baik");
        cek("Terlambat 5 hari, 2 buku -> denda Rp 10.000 BELUM_LUNAS (aturan 3 & 4)",
                r2.getHariTerlambat() == 5 && r2.getDenda() == 10000 && "BELUM_LUNAS".equals(r2.getStatusDenda()));
        harusGagal("Anggota 7 kini punya denda -> tidak bisa pinjam", ValidasiException.class,
                () -> ps.simpan(anggota(7), List.of(new DetailPeminjaman(buku(10), "Baik")), 7));
        Pengembalian dendaA7 = pgs.getDendaBelumLunas().stream()
                .filter(x -> x.getId() == r2.getId()).findFirst().orElseThrow();
        pgs.lunasiDenda(dendaA7.getId());
        harusGagal("Lunasi dua kali", ValidasiException.class, () -> pgs.lunasiDenda(dendaA7.getId()));
        Peminjaman p3 = ps.simpan(anggota(7), List.of(new DetailPeminjaman(buku(10), "Baik")), 7);
        cek("Setelah lunas, anggota 7 bisa pinjam lagi", p3.getId() > 0);

        System.out.println("== Laporan & ekspor ==");
        LaporanService ls = new LaporanService();
        LocalDate dari = LocalDate.now().minusDays(60);
        LocalDate sampai = LocalDate.now();
        List<String[]> pop = ls.tampilkan(JenisLaporan.BUKU_TERPOPULER, dari, sampai, 0, null);
        cek("Buku terpopuler #1 Laskar Pelangi", !pop.isEmpty() && pop.get(0)[2].equals("Laskar Pelangi"));
        cek("Buku terpopuler filter kategori TI", ls.tampilkan(JenisLaporan.BUKU_TERPOPULER, dari, sampai, 5, null)
                .stream().allMatch(r -> r[4].equals("Teknologi Informasi")));
        cek("Laporan peminjaman status DIPINJAM",
                ls.tampilkan(JenisLaporan.PEMINJAMAN, dari, sampai, 0, "DIPINJAM").stream().allMatch(r -> r[6].equals("DIPINJAM")));
        cek("Anggota terlambat berisi PJ-SEED-008",
                ls.tampilkan(JenisLaporan.ANGGOTA_TERLAMBAT, dari, sampai, 0, null).stream().anyMatch(r -> r[4].equals("PJ-SEED-008")));
        List<String[]> denda = ls.tampilkan(JenisLaporan.REKAP_DENDA, dari, sampai, 0, null);
        cek("Rekap denda ada baris TOTAL", denda.get(denda.size() - 1)[0].equals("TOTAL"));
        java.util.Map<String, Integer> grafikDenda = ls.dendaHarianDashboard();
        cek("Grafik denda dashboard: 7 hari, hari ini di akhir",
                grafikDenda.size() == 7 && grafikDenda.keySet().stream().reduce((a, b) -> b).get().endsWith("(hari ini)"));
        cek("Grafik denda: 4 hari lalu Rp 10.000 (PJ-SEED-005)",
                grafikDenda.get(FormatUtil.tanggalPendek(LocalDate.now().minusDays(4))) == 10000);
        harusGagal("Rentang tanggal terbalik", ValidasiException.class,
                () -> ls.tampilkan(JenisLaporan.PEMINJAMAN, sampai, dari, 0, null));
        File csv = ls.ekspor(new CsvExporter(), JenisLaporan.REKAP_DENDA, "uji", denda, new File(System.getProperty("java.io.tmpdir"), "sipus-denda"));
        File txt = ls.ekspor(new TxtExporter(), JenisLaporan.REKAP_DENDA, "uji", denda, new File(System.getProperty("java.io.tmpdir"), "sipus-denda"));
        cek("Ekspor CSV (ekstensi otomatis)", csv.getName().equals("sipus-denda.csv") && csv.length() > 0);
        cek("Ekspor TXT", txt.getName().equals("sipus-denda.txt") && Files.readString(txt.toPath()).contains("REKAP DENDA"));

        System.out.println("== User ==");
        UserService us = new UserService();
        harusGagal("Password terlalu pendek", ValidasiException.class, () -> us.simpan(0, "baru", "Baru", "PETUGAS", "123"));
        harusGagal("Hapus akun sendiri", ValidasiException.class, () -> us.hapus(admin.getId()));
        harusGagal("Hapus user yang mencatat transaksi", ValidasiException.class, () -> us.hapus(3));
        us.simpan(0, "uji.petugas", "Petugas Uji", "PETUGAS", "rahasia1");
        User uji = auth.login("uji.petugas", "rahasia1");
        cek("User baru bisa login", uji instanceof Petugas);
        auth.login("admin", "admin123");
        us.hapus(uji.getId());
        cek("User baru dihapus", us.cari("uji.petugas").isEmpty());

        System.out.println("== Log ==");
        cek("Log aktivitas tercatat", ls.getLog(100).size() > 10);
        cek("CHECK stok_tersedia >= 0 dijaga DB", cekConstraint());

        System.out.println();
        System.out.println("HASIL: " + lulus + " lulus, " + gagal + " gagal");
        System.exit(gagal == 0 ? 0 : 1);
    }

    private static boolean cekConstraint() {
        try (Connection c = DatabaseConnection.getConnection(); Statement s = c.createStatement()) {
            s.executeUpdate("UPDATE buku SET stok_tersedia = -1 WHERE id = 1");
            return false;
        } catch (SQLException e) {
            return true;
        }
    }
}

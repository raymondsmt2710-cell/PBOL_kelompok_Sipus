package util;

/**
 * Semua angka aturan bisnis dan label menu dikumpulkan di sini
 * supaya mudah diubah tanpa mencari ke seluruh kode.
 */
public final class Konstanta {

    private Konstanta() {
    }

    public static final String APP_NAME = "SIPUS";
    public static final String APP_FULL = "Sistem Informasi Perpustakaan Sekolah";
    public static final String APP_VERSION = "1.0.0";

    // ===== Aturan bisnis =====
    /** Aturan 1: maksimal buku yang belum dikembalikan per anggota. */
    public static final int MAX_PINJAM_AKTIF = 3;
    /** Aturan 3: lama pinjam maksimal (hari). */
    public static final int MAX_HARI_PINJAM = 7;
    /** Aturan 4: tarif denda per buku per hari keterlambatan (rupiah). */
    public static final int TARIF_DENDA_PER_HARI = 1000;
    /** Rentang hari grafik denda di dashboard. */
    public static final int HARI_GRAFIK_DENDA = 7;
    /** Stok tersedia <= nilai ini ditandai kuning. */
    public static final int BATAS_STOK_MENIPIS = 2;
    public static final int MIN_PANJANG_PASSWORD = 6;
    /** Validasi data buku. */
    public static final int TAHUN_TERBIT_MIN = 1900;
    public static final int STOK_TOTAL_MAKS = 1000;

    // ===== Nilai enum di database =====
    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_PETUGAS = "PETUGAS";

    public static final String JENIS_SISWA = "SISWA";
    public static final String JENIS_GURU = "GURU";

    public static final String STATUS_DIPINJAM = "DIPINJAM";
    public static final String STATUS_DIKEMBALIKAN = "DIKEMBALIKAN";
    // status_item di detail_peminjaman memakai dua nilai yang sama: DIPINJAM / DIKEMBALIKAN

    public static final String DENDA_LUNAS = "LUNAS";
    public static final String DENDA_BELUM_LUNAS = "BELUM_LUNAS";
    public static final String DENDA_TIDAK_ADA = "TIDAK_ADA";

    public static final String[] KONDISI_BUKU = {"Baik", "Cukup", "Rusak Ringan", "Rusak Berat"};

    // ===== Label menu (dipakai User.getMenuDiizinkan) =====
    public static final String MENU_DASHBOARD = "Dashboard";
    public static final String MENU_KATEGORI = "Master Kategori";
    public static final String MENU_BUKU = "Master Buku";
    public static final String MENU_ANGGOTA = "Master Anggota";
    public static final String MENU_USER = "Master User";
    public static final String MENU_PEMINJAMAN = "Peminjaman";
    public static final String MENU_PENGEMBALIAN = "Pengembalian";
    public static final String MENU_LAPORAN = "Laporan";
    public static final String MENU_LOG = "Log Aktivitas";

    // ===== Aksi log =====
    public static final String LOG_LOGIN = "LOGIN";
    public static final String LOG_LOGOUT = "LOGOUT";
    public static final String LOG_TAMBAH = "TAMBAH";
    public static final String LOG_UBAH = "UBAH";
    public static final String LOG_HAPUS = "HAPUS";
    public static final String LOG_PINJAM = "PINJAM";
    public static final String LOG_KEMBALI = "KEMBALI";
    public static final String LOG_BAYAR = "BAYAR_DENDA";
    public static final String LOG_EKSPOR = "EKSPOR";
}

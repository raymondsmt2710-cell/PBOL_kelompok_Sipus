package util;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

/**
 * Method static untuk format tanggal, rupiah, kode transaksi, dan hitung denda.
 * (Materi 01: method static, Materi 03: String.format)
 */
public final class FormatUtil {

    private static final Locale ID = Locale.forLanguageTag("id-ID");
    private static final DateTimeFormatter TGL = DateTimeFormatter.ofPattern("dd MMM yyyy", ID);
    private static final DateTimeFormatter TGL_PENDEK = DateTimeFormatter.ofPattern("dd MMM", ID);
    private static final DateTimeFormatter TGL_JAM = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm", ID);
    private static final DateTimeFormatter KODE = DateTimeFormatter.BASIC_ISO_DATE; // yyyyMMdd

    private FormatUtil() {
    }

    public static String tanggal(LocalDate tgl) {
        return tgl == null ? "-" : tgl.format(TGL);
    }

    /** Tanggal tanpa tahun untuk label grafik, contoh: 27 Nov. */
    public static String tanggalPendek(LocalDate tgl) {
        return tgl == null ? "-" : tgl.format(TGL_PENDEK);
    }

    public static String tanggalJam(LocalDateTime waktu) {
        return waktu == null ? "-" : waktu.format(TGL_JAM);
    }

    public static String rupiah(long nominal) {
        return "Rp " + NumberFormat.getIntegerInstance(ID).format(nominal);
    }

    /** Contoh hasil: PJ-20261122-001 */
    public static String kodeTransaksi(String prefix, LocalDate tanggal, int urutan) {
        return String.format("%s-%s-%03d", prefix, tanggal.format(KODE), urutan);
    }

    /** Hari terlambat, tidak pernah negatif. */
    public static int hariTerlambat(LocalDate rencanaKembali, LocalDate tglKembali) {
        if (rencanaKembali == null || tglKembali == null) {
            return 0;
        }
        long selisih = ChronoUnit.DAYS.between(rencanaKembali, tglKembali);
        return (int) Math.max(0, selisih);
    }

    /** Aturan 4: denda untuk satu buku = hari terlambat x tarif per hari. */
    public static long hitungDenda(int hariTerlambat) {
        return hitungDenda(hariTerlambat, 1);
    }

    /** Aturan 4 (overloading): denda = hari terlambat x tarif per hari x jumlah buku. */
    public static long hitungDenda(int hariTerlambat, int jumlahBuku) {
        return (long) Math.max(0, hariTerlambat) * Konstanta.TARIF_DENDA_PER_HARI * Math.max(0, jumlahBuku);
    }

    public static boolean kosong(String s) {
        return s == null || s.trim().isEmpty();
    }
}

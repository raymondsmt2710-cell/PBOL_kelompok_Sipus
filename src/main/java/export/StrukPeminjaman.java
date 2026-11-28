package export;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import model.DetailPeminjaman;
import model.Peminjaman;
import util.FormatUtil;
import util.Konstanta;

/** Menulis struk peminjaman ke folder struk/ setelah transaksi tersimpan. */
public final class StrukPeminjaman {

    private static final int LEBAR = 42;

    private StrukPeminjaman() {
    }

    public static File tulis(Peminjaman p) throws IOException {
        File folder = new File("struk");
        if (!folder.exists() && !folder.mkdirs()) {
            throw new IOException("Folder struk/ tidak bisa dibuat.");
        }
        File file = new File(folder, p.getKodePinjam() + ".txt");
        String nl = System.lineSeparator();
        String garis = "=".repeat(LEBAR);

        try (BufferedWriter w = Files.newBufferedWriter(file.toPath(), StandardCharsets.UTF_8)) {
            w.write(tengah("PERPUSTAKAAN SEKOLAH") + nl);
            w.write(tengah(Konstanta.APP_NAME + " - Struk Peminjaman") + nl);
            w.write(garis + nl);
            w.write(String.format("%-14s: %s%n", "Kode", p.getKodePinjam()));
            w.write(String.format("%-14s: %s%n", "Anggota", p.getNoInduk() + " - " + p.getNamaAnggota()));
            w.write(String.format("%-14s: %s%n", "Tgl pinjam", FormatUtil.tanggal(p.getTglPinjam())));
            w.write(String.format("%-14s: %s%n", "Wajib kembali", FormatUtil.tanggal(p.getTglRencanaKembali())));
            w.write(String.format("%-14s: %s%n", "Petugas", p.getNamaUser()));
            w.write(garis + nl);
            int no = 1;
            for (DetailPeminjaman d : p.getDetail()) {
                w.write(String.format("%d. %s%n   %s [%s]%n", no++, d.getKodeBuku(),
                        potong(d.getJudul(), LEBAR - 3), d.getKondisiSaatPinjam()));
            }
            w.write(garis + nl);
            w.write("Keterlambatan dikenakan denda" + nl);
            w.write(FormatUtil.rupiah(Konstanta.TARIF_DENDA_PER_HARI) + " per buku per hari." + nl);
            w.write(tengah("Terima kasih") + nl);
        }
        return file;
    }

    private static String tengah(String s) {
        int kiri = Math.max(0, (LEBAR - s.length()) / 2);
        return " ".repeat(kiri) + s;
    }

    private static String potong(String s, int max) {
        return s.length() <= max ? s : s.substring(0, max - 3) + "...";
    }
}

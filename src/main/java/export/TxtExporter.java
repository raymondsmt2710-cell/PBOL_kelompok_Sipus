package export;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.util.List;
import util.FormatUtil;
import util.Konstanta;

/** Ekspor ke teks berkolom rata (siap cetak). */
public class TxtExporter implements LaporanExporter {

    @Override
    public void ekspor(String judul, String keterangan, String[] header, List<String[]> rows, File tujuan)
            throws IOException {
        int[] lebar = new int[header.length];
        for (int i = 0; i < header.length; i++) {
            lebar[i] = header[i].length();
        }
        for (String[] r : rows) {
            for (int i = 0; i < r.length && i < lebar.length; i++) {
                lebar[i] = Math.max(lebar[i], r[i] == null ? 1 : r[i].length());
            }
        }
        int total = 0;
        for (int l : lebar) {
            total += l + 3;
        }
        String garis = "-".repeat(Math.max(total, 40));

        try (BufferedWriter w = Files.newBufferedWriter(tujuan.toPath(), StandardCharsets.UTF_8)) {
            String nl = System.lineSeparator();
            w.write(Konstanta.APP_NAME + " - " + Konstanta.APP_FULL + nl);
            w.write("LAPORAN " + judul.toUpperCase() + nl);
            if (keterangan != null && !keterangan.isEmpty()) {
                w.write(keterangan + nl);
            }
            w.write("Dicetak: " + FormatUtil.tanggalJam(LocalDateTime.now()) + nl);
            w.write(garis + nl);
            w.write(baris(header, lebar) + nl);
            w.write(garis + nl);
            for (String[] r : rows) {
                w.write(baris(r, lebar) + nl);
            }
            w.write(garis + nl);
            w.write("Jumlah baris: " + rows.size() + nl);
        }
    }

    private String baris(String[] kolom, int[] lebar) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < lebar.length; i++) {
            String v = i < kolom.length && kolom[i] != null ? kolom[i] : "";
            sb.append(String.format("%-" + lebar[i] + "s", v));
            if (i < lebar.length - 1) {
                sb.append(" | ");
            }
        }
        return sb.toString().stripTrailing();
    }

    @Override
    public String getEkstensi() {
        return ".txt";
    }

    @Override
    public String getDeskripsi() {
        return "Teks (.txt)";
    }
}

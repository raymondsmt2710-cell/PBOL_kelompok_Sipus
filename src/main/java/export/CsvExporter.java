package export;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;

public class CsvExporter implements LaporanExporter {

    private static final char PEMISAH = ';';

    @Override
    public void ekspor(String judul, String keterangan, String[] header, List<String[]> rows, File tujuan)
            throws IOException {
        try (BufferedWriter w = Files.newBufferedWriter(tujuan.toPath(), StandardCharsets.UTF_8)) {
            w.write('﻿');
            w.write(baris(header));
            for (String[] r : rows) {
                w.write(baris(r));
            }
        }
    }

    private String baris(String[] kolom) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < kolom.length; i++) {
            if (i > 0) {
                sb.append(PEMISAH);
            }
            sb.append(escape(kolom[i]));
        }
        return sb.append(System.lineSeparator()).toString();
    }

    private String escape(String nilai) {
        if (nilai == null) {
            return "";
        }
        boolean perluKutip = nilai.indexOf(PEMISAH) >= 0 || nilai.contains("\"")
                || nilai.contains("\n") || nilai.contains(",");
        String hasil = nilai.replace("\"", "\"\"");
        return perluKutip ? "\"" + hasil + "\"" : hasil;
    }

    @Override
    public String getEkstensi() {
        return ".csv";
    }

    @Override
    public String getDeskripsi() {
        return "CSV (Excel)";
    }
}

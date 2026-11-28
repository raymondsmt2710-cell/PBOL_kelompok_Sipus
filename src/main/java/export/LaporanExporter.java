package export;

import java.io.File;
import java.io.IOException;
import java.util.List;

/** Kontrak ekspor laporan; implementasi: CsvExporter dan TxtExporter. */
public interface LaporanExporter {

    void ekspor(String judul, String keterangan, String[] header, List<String[]> rows, File tujuan)
            throws IOException;

    /** Contoh: ".csv" */
    String getEkstensi();

    String getDeskripsi();
}

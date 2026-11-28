package export;

import java.io.File;
import java.io.IOException;
import java.util.List;

public interface LaporanExporter {

    void ekspor(String judul, String keterangan, String[] header, List<String[]> rows, File tujuan)
            throws IOException;

    String getEkstensi();

    String getDeskripsi();
}

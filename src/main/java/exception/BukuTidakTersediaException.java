package exception;

/** Aturan 2: buku dengan stok_tersedia = 0 tidak bisa dipinjam. */
public class BukuTidakTersediaException extends ValidasiException {

    private final String kodeBuku;

    public BukuTidakTersediaException(String kodeBuku, String judul) {
        super("Buku \"" + judul + "\" (" + kodeBuku + ") sedang tidak tersedia (stok habis).");
        this.kodeBuku = kodeBuku;
    }

    public String getKodeBuku() {
        return kodeBuku;
    }
}

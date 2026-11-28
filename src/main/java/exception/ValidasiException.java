package exception;

/**
 * Checked exception untuk pelanggaran aturan bisnis / input tidak valid.
 * Pesannya langsung ditampilkan ke pengguna.
 */
public class ValidasiException extends Exception {

    public ValidasiException(String pesan) {
        super(pesan);
    }

    public ValidasiException(String pesan, Throwable penyebab) {
        super(pesan, penyebab);
    }
}

package model;

import java.time.LocalDate;
import util.FormatUtil;

/**
 * Abstract class induk Peminjaman dan Pengembalian (Materi 06).
 * Setiap turunan wajib meng-override hitungDenda() dengan caranya sendiri.
 */
public abstract class Transaksi {

    private int id;
    private int idUser;
    private String namaUser;

    protected Transaksi() {
    }

    protected Transaksi(int id, int idUser) {
        this.id = id;
        this.idUser = idUser;
    }

    /** Peminjaman: estimasi bila dikembalikan hari ini. Pengembalian: denda final. */
    public abstract long hitungDenda();

    public abstract String getJenisTransaksi();

    /** Aturan 4: denda = hari terlambat x tarif x jumlah buku. */
    protected static long dendaAntara(LocalDate rencanaKembali, LocalDate tanggalAcuan, int jumlahBuku) {
        return FormatUtil.hitungDenda(FormatUtil.hariTerlambat(rencanaKembali, tanggalAcuan), jumlahBuku);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdUser() {
        return idUser;
    }

    public void setIdUser(int idUser) {
        this.idUser = idUser;
    }

    public String getNamaUser() {
        return namaUser;
    }

    public void setNamaUser(String namaUser) {
        this.namaUser = namaUser;
    }
}

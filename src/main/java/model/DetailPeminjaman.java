package model;

import java.time.LocalDate;
import util.Konstanta;

public class DetailPeminjaman {

    private int id;
    private int idPeminjaman;
    private int idBuku;
    private String kodeBuku;
    private String judul;
    private String kondisiSaatPinjam;
    /** Pengembalian sebagian: status dicatat per buku (DIPINJAM / DIKEMBALIKAN). */
    private String statusItem = Konstanta.STATUS_DIPINJAM;
    private LocalDate tglKembali;

    public DetailPeminjaman() {
    }

    /** Item keranjang (belum tersimpan). */
    public DetailPeminjaman(Buku buku, String kondisi) {
        this(0, 0, buku.getId(), buku.getKodeBuku(), buku.getJudul(), kondisi);
    }

    public DetailPeminjaman(int id, int idPeminjaman, int idBuku, String kodeBuku,
            String judul, String kondisiSaatPinjam) {
        this(id, idPeminjaman, idBuku, kodeBuku, judul, kondisiSaatPinjam, Konstanta.STATUS_DIPINJAM, null);
    }

    /** Detail yang dibaca dari database, lengkap dengan status pengembaliannya. */
    public DetailPeminjaman(int id, int idPeminjaman, int idBuku, String kodeBuku, String judul,
            String kondisiSaatPinjam, String statusItem, LocalDate tglKembali) {
        this.id = id;
        this.idPeminjaman = idPeminjaman;
        this.idBuku = idBuku;
        this.kodeBuku = kodeBuku;
        this.judul = judul;
        this.kondisiSaatPinjam = kondisiSaatPinjam;
        this.statusItem = statusItem;
        this.tglKembali = tglKembali;
    }

    /** true jika buku ini belum dikembalikan. */
    public boolean isDipinjam() {
        return Konstanta.STATUS_DIPINJAM.equals(statusItem);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdPeminjaman() {
        return idPeminjaman;
    }

    public void setIdPeminjaman(int idPeminjaman) {
        this.idPeminjaman = idPeminjaman;
    }

    public int getIdBuku() {
        return idBuku;
    }

    public void setIdBuku(int idBuku) {
        this.idBuku = idBuku;
    }

    public String getKodeBuku() {
        return kodeBuku;
    }

    public void setKodeBuku(String kodeBuku) {
        this.kodeBuku = kodeBuku;
    }

    public String getJudul() {
        return judul;
    }

    public void setJudul(String judul) {
        this.judul = judul;
    }

    public String getKondisiSaatPinjam() {
        return kondisiSaatPinjam;
    }

    public void setKondisiSaatPinjam(String kondisiSaatPinjam) {
        this.kondisiSaatPinjam = kondisiSaatPinjam;
    }

    public String getStatusItem() {
        return statusItem;
    }

    public void setStatusItem(String statusItem) {
        this.statusItem = statusItem;
    }

    public LocalDate getTglKembali() {
        return tglKembali;
    }

    public void setTglKembali(LocalDate tglKembali) {
        this.tglKembali = tglKembali;
    }
}

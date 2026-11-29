
package model;

import java.time.LocalDate;
import util.FormatUtil;

public class Pengembalian extends Transaksi {

    private int idPeminjaman;
    private String kodePinjam;
    private int idAnggota;
    private String namaAnggota;
    private String noInduk;
    private LocalDate tglRencanaKembali;
    private LocalDate tglKembali;
    private int jumlahBuku;
    private int hariTerlambat;
    private long denda;
    private String statusDenda;
    private String catatanKondisi;

    public Pengembalian() {
    }

    public Pengembalian(int idPeminjaman, int idUser,
                        LocalDate tglRencanaKembali, LocalDate tglKembali,
                        int jumlahBuku, String catatanKondisi) {
        super(0, idUser);
        this.idPeminjaman = idPeminjaman;
        this.tglRencanaKembali = tglRencanaKembali;
        this.tglKembali = tglKembali;
        this.jumlahBuku = jumlahBuku;
        this.catatanKondisi = catatanKondisi;
        this.hariTerlambat =
                Math.max(0, FormatUtil.hariTerlambat(tglRencanaKembali, tglKembali));
        this.denda = FormatUtil.hitungDenda(hariTerlambat, jumlahBuku);
    }

    @Override
    public long hitungDenda() {
        return FormatUtil.hitungDenda(hariTerlambat, jumlahBuku);
    }

    @Override
    public String getJenisTransaksi() {
        return "Pengembalian";
    }

    public int getIdPeminjaman() {
        return idPeminjaman;
    }

    public void setIdPeminjaman(int idPeminjaman) {
        this.idPeminjaman = idPeminjaman;
    }

    public String getKodePinjam() {
        return kodePinjam;
    }

    public void setKodePinjam(String kodePinjam) {
        this.kodePinjam = kodePinjam;
    }

    public int getIdAnggota() {
        return idAnggota;
    }

    public void setIdAnggota(int idAnggota) {
        this.idAnggota = idAnggota;
    }

    public String getNamaAnggota() {
        return namaAnggota;
    }

    public void setNamaAnggota(String namaAnggota) {
        this.namaAnggota = namaAnggota;
    }

    public String getNoInduk() {
        return noInduk;
    }

    public void setNoInduk(String noInduk) {
        this.noInduk = noInduk;
    }

    public LocalDate getTglRencanaKembali() {
        return tglRencanaKembali;
    }

    public void setTglRencanaKembali(LocalDate tglRencanaKembali) {
        this.tglRencanaKembali = tglRencanaKembali;
    }

    public LocalDate getTglKembali() {
        return tglKembali;
    }

    public void setTglKembali(LocalDate tglKembali) {
        this.tglKembali = tglKembali;
    }

    public int getJumlahBuku() {
        return jumlahBuku;
    }

    public void setJumlahBuku(int jumlahBuku) {
        this.jumlahBuku = jumlahBuku;
    }

    public int getHariTerlambat() {
        return hariTerlambat;
    }

    public void setHariTerlambat(int hariTerlambat) {
        this.hariTerlambat = hariTerlambat;
    }

    public long getDenda() {
        return denda;
    }

    public void setDenda(long denda) {
        this.denda = denda;
    }

    public String getStatusDenda() {
        return statusDenda;
    }

    public void setStatusDenda(String statusDenda) {
        this.statusDenda = statusDenda;
    }

    public String getCatatanKondisi() {
        return catatanKondisi;
    }

    public void setCatatanKondisi(String catatanKondisi) {
        this.catatanKondisi = catatanKondisi;
    }
}

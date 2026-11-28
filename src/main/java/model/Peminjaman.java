package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import util.FormatUtil;
import util.Konstanta;

public class Peminjaman extends Transaksi {

    private String kodePinjam;
    private int idAnggota;
    private String namaAnggota;
    private String noInduk;
    private LocalDate tglPinjam;
    private LocalDate tglRencanaKembali;
    private String status = Konstanta.STATUS_DIPINJAM;
    private int jumlahBuku;
    /** Buku yang belum dikembalikan (bisa lebih kecil dari jumlahBuku bila sudah kembali sebagian). */
    private int jumlahBukuAktif;
    private final List<DetailPeminjaman> detail = new ArrayList<>();

    public Peminjaman() {
    }

    public Peminjaman(int idAnggota, int idUser, LocalDate tglPinjam, LocalDate tglRencanaKembali) {
        this(0, null, idAnggota, idUser, tglPinjam, tglRencanaKembali, Konstanta.STATUS_DIPINJAM);
    }

    public Peminjaman(int id, String kodePinjam, int idAnggota, int idUser,
            LocalDate tglPinjam, LocalDate tglRencanaKembali, String status) {
        super(id, idUser);
        this.kodePinjam = kodePinjam;
        this.idAnggota = idAnggota;
        this.tglPinjam = tglPinjam;
        this.tglRencanaKembali = tglRencanaKembali;
        this.status = status;
    }

    public int getHariTerlambat() {
        return FormatUtil.hariTerlambat(tglRencanaKembali, LocalDate.now());
    }

    public boolean isTerlambat() {
        return Konstanta.STATUS_DIPINJAM.equals(status) && getHariTerlambat() > 0;
    }

    /** Estimasi denda jika semua buku yang belum kembali dikembalikan hari ini. */
    @Override
    public long hitungDenda() {
        return dendaAntara(tglRencanaKembali, LocalDate.now(), jumlahBukuAktif);
    }

    @Override
    public String getJenisTransaksi() {
        return "Peminjaman";
    }

    public void tambahDetail(DetailPeminjaman d) {
        detail.add(d);
        jumlahBuku = detail.size();
        jumlahBukuAktif = jumlahBuku;
    }

    public List<DetailPeminjaman> getDetail() {
        return detail;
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

    public LocalDate getTglPinjam() {
        return tglPinjam;
    }

    public void setTglPinjam(LocalDate tglPinjam) {
        this.tglPinjam = tglPinjam;
    }

    public LocalDate getTglRencanaKembali() {
        return tglRencanaKembali;
    }

    public void setTglRencanaKembali(LocalDate tglRencanaKembali) {
        this.tglRencanaKembali = tglRencanaKembali;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getJumlahBuku() {
        return jumlahBuku;
    }

    public void setJumlahBuku(int jumlahBuku) {
        this.jumlahBuku = jumlahBuku;
    }

    public int getJumlahBukuAktif() {
        return jumlahBukuAktif;
    }

    public void setJumlahBukuAktif(int jumlahBukuAktif) {
        this.jumlahBukuAktif = jumlahBukuAktif;
    }
}

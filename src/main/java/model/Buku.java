package model;

import util.Konstanta;

public class Buku {

    private int id;
    private String kodeBuku;
    private String judul;
    private String pengarang;
    private String penerbit;
    private int tahunTerbit;
    private int idKategori;
    private String namaKategori;
    private int stokTotal;
    private int stokTersedia;

    public Buku() {
    }

    /** Untuk data baru (belum punya id). */
    public Buku(String kodeBuku, String judul, String pengarang, String penerbit,
            int tahunTerbit, int idKategori, int stokTotal) {
        this(0, kodeBuku, judul, pengarang, penerbit, tahunTerbit, idKategori, stokTotal, stokTotal);
    }

    /** Untuk data dari database. */
    public Buku(int id, String kodeBuku, String judul, String pengarang, String penerbit,
            int tahunTerbit, int idKategori, int stokTotal, int stokTersedia) {
        this.id = id;
        this.kodeBuku = kodeBuku;
        this.judul = judul;
        this.pengarang = pengarang;
        this.penerbit = penerbit;
        this.tahunTerbit = tahunTerbit;
        this.idKategori = idKategori;
        this.stokTotal = stokTotal;
        this.stokTersedia = stokTersedia;
    }

    public boolean isTersedia() {
        return stokTersedia > 0;
    }

    public boolean isStokMenipis() {
        return stokTersedia <= Konstanta.BATAS_STOK_MENIPIS;
    }

    public int getSedangDipinjam() {
        return stokTotal - stokTersedia;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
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

    public String getPengarang() {
        return pengarang;
    }

    public void setPengarang(String pengarang) {
        this.pengarang = pengarang;
    }

    public String getPenerbit() {
        return penerbit;
    }

    public void setPenerbit(String penerbit) {
        this.penerbit = penerbit;
    }

    public int getTahunTerbit() {
        return tahunTerbit;
    }

    public void setTahunTerbit(int tahunTerbit) {
        this.tahunTerbit = tahunTerbit;
    }

    public int getIdKategori() {
        return idKategori;
    }

    public void setIdKategori(int idKategori) {
        this.idKategori = idKategori;
    }

    public String getNamaKategori() {
        return namaKategori;
    }

    public void setNamaKategori(String namaKategori) {
        this.namaKategori = namaKategori;
    }

    public int getStokTotal() {
        return stokTotal;
    }

    public void setStokTotal(int stokTotal) {
        this.stokTotal = stokTotal;
    }

    public int getStokTersedia() {
        return stokTersedia;
    }

    public void setStokTersedia(int stokTersedia) {
        this.stokTersedia = stokTersedia;
    }

    @Override
    public String toString() {
        return kodeBuku + " - " + judul + " (sisa " + stokTersedia + ")";
    }
}

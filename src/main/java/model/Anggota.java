package model;

public class Anggota {

    private int id;
    private String noInduk;
    private String nama;
    private String jenis; // SISWA / GURU
    private String kontak;

    public Anggota() {
    }

    public Anggota(String noInduk, String nama, String jenis, String kontak) {
        this(0, noInduk, nama, jenis, kontak);
    }

    public Anggota(int id, String noInduk, String nama, String jenis, String kontak) {
        this.id = id;
        this.noInduk = noInduk;
        this.nama = nama;
        this.jenis = jenis;
        this.kontak = kontak;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNoInduk() {
        return noInduk;
    }

    public void setNoInduk(String noInduk) {
        this.noInduk = noInduk;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getJenis() {
        return jenis;
    }

    public void setJenis(String jenis) {
        this.jenis = jenis;
    }

    public String getKontak() {
        return kontak;
    }

    public void setKontak(String kontak) {
        this.kontak = kontak;
    }

    @Override
    public String toString() {
        return noInduk + " - " + nama + " (" + jenis + ")";
    }
}

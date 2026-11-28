package model;

public class KategoriBuku {

    private int id;
    private String namaKategori;

    public KategoriBuku() {
        this(0, "");
    }

    public KategoriBuku(String namaKategori) {
        this(0, namaKategori);
    }

    public KategoriBuku(int id, String namaKategori) {
        this.id = id;
        this.namaKategori = namaKategori;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNamaKategori() {
        return namaKategori;
    }

    public void setNamaKategori(String namaKategori) {
        this.namaKategori = namaKategori;
    }

    /** Ditampilkan langsung oleh JComboBox. */
    @Override
    public String toString() {
        return namaKategori;
    }
}

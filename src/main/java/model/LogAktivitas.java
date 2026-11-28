package model;

import java.time.LocalDateTime;

public class LogAktivitas {

    private final int id;
    private final String namaUser;
    private final String aksi;
    private final String keterangan;
    private final LocalDateTime waktu;

    public LogAktivitas(int id, String namaUser, String aksi, String keterangan, LocalDateTime waktu) {
        this.id = id;
        this.namaUser = namaUser;
        this.aksi = aksi;
        this.keterangan = keterangan;
        this.waktu = waktu;
    }

    public int getId() {
        return id;
    }

    public String getNamaUser() {
        return namaUser;
    }

    public String getAksi() {
        return aksi;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public LocalDateTime getWaktu() {
        return waktu;
    }
}

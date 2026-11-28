package model;

import java.util.List;
import util.Konstanta;

/**
 * Superclass untuk Admin dan Petugas (Materi 05 inheritance).
 * getMenuDiizinkan() adalah titik demo polymorphism (Materi 06):
 * pemanggilan yang sama menghasilkan menu berbeda tergantung objeknya.
 */
public abstract class User {

    private int id;
    private String username;
    private String passwordHash;
    private String nama;

    protected User(String username, String passwordHash, String nama) {
        this(0, username, passwordHash, nama);
    }

    protected User(int id, String username, String passwordHash, String nama) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.nama = nama;
    }

    public abstract String getRole();

    public abstract List<String> getMenuDiizinkan();

    /** Aturan 8: hanya Admin yang boleh mengelola user & menghapus data master. */
    public boolean bisaKelolaMaster() {
        return false;
    }

    public boolean bolehAkses(String menu) {
        return getMenuDiizinkan().contains(menu);
    }

    /** Factory: membuat objek turunan yang tepat dari nilai kolom role. */
    public static User buat(String role, int id, String username, String hash, String nama) {
        if (Konstanta.ROLE_ADMIN.equalsIgnoreCase(role)) {
            return new Admin(id, username, hash, nama);
        }
        return new Petugas(id, username, hash, nama);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    @Override
    public String toString() {
        return nama + " (" + getRole() + ")";
    }
}

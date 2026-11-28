package model;

import java.util.List;
import util.Konstanta;

public class Admin extends User {

    public Admin(String username, String passwordHash, String nama) {
        super(username, passwordHash, nama);
    }

    public Admin(int id, String username, String passwordHash, String nama) {
        super(id, username, passwordHash, nama);
    }

    @Override
    public String getRole() {
        return Konstanta.ROLE_ADMIN;
    }

    @Override
    public List<String> getMenuDiizinkan() {
        return List.of(
                Konstanta.MENU_DASHBOARD,
                Konstanta.MENU_KATEGORI,
                Konstanta.MENU_BUKU,
                Konstanta.MENU_ANGGOTA,
                Konstanta.MENU_USER,
                Konstanta.MENU_PEMINJAMAN,
                Konstanta.MENU_PENGEMBALIAN,
                Konstanta.MENU_LAPORAN,
                Konstanta.MENU_LOG);
    }

    @Override
    public boolean bisaKelolaMaster() {
        return true;
    }
}

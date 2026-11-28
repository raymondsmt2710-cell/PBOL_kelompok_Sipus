package model;

import java.util.List;
import util.Konstanta;

public class Petugas extends User {

    public Petugas(String username, String passwordHash, String nama) {
        super(username, passwordHash, nama);
    }

    public Petugas(int id, String username, String passwordHash, String nama) {
        super(id, username, passwordHash, nama);
    }

    @Override
    public String getRole() {
        return Konstanta.ROLE_PETUGAS;
    }

    @Override
    public List<String> getMenuDiizinkan() {
        // Petugas: Master Buku hanya lihat, tanpa Kategori/User/Laporan/Log
        return List.of(
                Konstanta.MENU_DASHBOARD,
                Konstanta.MENU_BUKU,
                Konstanta.MENU_ANGGOTA,
                Konstanta.MENU_PEMINJAMAN,
                Konstanta.MENU_PENGEMBALIAN);
    }
}

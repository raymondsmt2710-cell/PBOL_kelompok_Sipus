package service;

import dao.LogDao;
import dao.UserDao;
import exception.ValidasiException;
import java.sql.SQLException;
import java.util.List;
import model.User;
import util.FormatUtil;
import util.Konstanta;
import util.PasswordUtil;

/** Seluruh operasi di sini khusus Admin (aturan 8). */
public class UserService {

    private final UserDao dao = new UserDao();
    private final LogDao logDao = new LogDao();

    public List<User> cari(String keyword) throws ValidasiException, SQLException {
        AuthService.wajibAdmin();
        return dao.cari(keyword == null ? "" : keyword.trim());
    }

    /**
     * @param passwordBaru boleh kosong saat ubah data (password lama dipertahankan).
     */
    public void simpan(int id, String username, String nama, String role, String passwordBaru)
            throws ValidasiException, SQLException {
        User admin = AuthService.wajibAdmin();
        if (FormatUtil.kosong(username) || FormatUtil.kosong(nama)) {
            throw new ValidasiException("Username dan nama wajib diisi.");
        }
        username = username.trim().toLowerCase();
        if (!username.matches("[a-z0-9_.]{3,50}")) {
            throw new ValidasiException("Username 3-50 karakter: huruf kecil, angka, titik, garis bawah.");
        }
        boolean baru = id == 0;
        boolean gantiPassword = !FormatUtil.kosong(passwordBaru);
        if (baru && !gantiPassword) {
            throw new ValidasiException("Password wajib diisi untuk user baru.");
        }
        if (gantiPassword && passwordBaru.length() < Konstanta.MIN_PANJANG_PASSWORD) {
            throw new ValidasiException("Password minimal " + Konstanta.MIN_PANJANG_PASSWORD + " karakter.");
        }
        if (dao.isUsernameDipakai(username, id)) {
            throw new ValidasiException("Username " + username + " sudah dipakai.");
        }
        if (!baru && id == admin.getId() && !Konstanta.ROLE_ADMIN.equals(role)) {
            throw new ValidasiException("Anda tidak bisa menurunkan role akun sendiri.");
        }

        String hash = gantiPassword ? PasswordUtil.hash(passwordBaru) : null;
        User u = User.buat(role, id, username, hash, nama.trim());
        if (baru) {
            dao.insert(u);
            AuthService.log(logDao, Konstanta.LOG_TAMBAH, "User: " + username + " (" + role + ")");
        } else {
            dao.update(u);
            AuthService.log(logDao, Konstanta.LOG_UBAH, "User: " + username + " (" + role + ")"
                    + (gantiPassword ? ", password direset" : ""));
        }
    }

    public void hapus(int id) throws ValidasiException, SQLException {
        User admin = AuthService.wajibAdmin();
        if (id == admin.getId()) {
            throw new ValidasiException("Anda tidak bisa menghapus akun sendiri.");
        }
        User target = dao.findById(id);
        if (target == null) {
            return;
        }
        if (target.bisaKelolaMaster() && dao.hitungAdmin() <= 1) {
            throw new ValidasiException("Minimal harus ada satu Admin.");
        }
        if (dao.isDipakai(id)) {
            throw new ValidasiException("User tidak bisa dihapus karena sudah mencatat transaksi.");
        }
        dao.delete(id);
        AuthService.log(logDao, Konstanta.LOG_HAPUS, "User: " + target.getUsername());
    }
}

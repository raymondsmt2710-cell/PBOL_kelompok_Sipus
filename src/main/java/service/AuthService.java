package service;

import dao.LogDao;
import dao.UserDao;
import exception.ValidasiException;
import java.sql.SQLException;
import model.User;
import util.FormatUtil;
import util.Konstanta;
import util.PasswordUtil;

/** Login, logout, dan sesi user yang sedang aktif. */
public class AuthService {

    private static User currentUser;

    private final UserDao userDao = new UserDao();
    private final LogDao logDao = new LogDao();

    public User login(String username, String password) throws ValidasiException, SQLException {
        if (FormatUtil.kosong(username) || FormatUtil.kosong(password)) {
            throw new ValidasiException("Username dan password wajib diisi.");
        }
        User user = userDao.findByUsername(username.trim());
        // Pesan dibuat sama agar tidak membocorkan username mana yang terdaftar
        if (user == null || !PasswordUtil.verifikasi(password, user.getPasswordHash())) {
            throw new ValidasiException("Username atau password salah.");
        }
        currentUser = user;
        logDao.catat(user.getId(), Konstanta.LOG_LOGIN, "Login sebagai " + user.getRole());
        return user;
    }

    public void logout() {
        if (currentUser != null) {
            logDao.catat(currentUser.getId(), Konstanta.LOG_LOGOUT, "Logout");
        }
        currentUser = null;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    /** Dipanggil service lain sebelum operasi yang butuh login. */
    public static User wajibLogin() throws ValidasiException {
        if (currentUser == null) {
            throw new ValidasiException("Sesi berakhir, silakan login kembali.");
        }
        return currentUser;
    }

    /** Aturan 8: operasi khusus Admin. */
    public static User wajibAdmin() throws ValidasiException {
        User u = wajibLogin();
        if (!u.bisaKelolaMaster()) {
            throw new ValidasiException("Hanya Admin yang boleh melakukan aksi ini.");
        }
        return u;
    }

    /** Helper untuk mencatat log atas nama user yang sedang login. */
    static void log(LogDao dao, String aksi, String ket) {
        dao.catat(currentUser == null ? null : currentUser.getId(), aksi, ket);
    }
}

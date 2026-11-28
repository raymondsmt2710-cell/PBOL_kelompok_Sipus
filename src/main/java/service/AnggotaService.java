package service;

import dao.AnggotaDao;
import dao.LogDao;
import exception.ValidasiException;
import java.sql.SQLException;
import java.util.List;
import model.Anggota;
import util.FormatUtil;
import util.Konstanta;

public class AnggotaService {

    private final AnggotaDao dao = new AnggotaDao();
    private final LogDao logDao = new LogDao();

    public List<Anggota> getAll() throws SQLException {
        return dao.findAll();
    }

    public List<Anggota> cari(String keyword) throws SQLException {
        return dao.cari(keyword == null ? "" : keyword.trim());
    }

    public int getBukuSedangDipinjam(int idAnggota) throws SQLException {
        return dao.hitungBukuSedangDipinjam(idAnggota);
    }

    public long getDendaBelumLunas(int idAnggota) throws SQLException {
        return dao.totalDendaBelumLunas(idAnggota);
    }

    /** Admin dan Petugas boleh menambah/mengubah anggota. */
    public void simpan(Anggota a) throws ValidasiException, SQLException {
        AuthService.wajibLogin();
        if (FormatUtil.kosong(a.getNoInduk()) || FormatUtil.kosong(a.getNama())) {
            throw new ValidasiException("No. induk dan nama wajib diisi.");
        }
        a.setNoInduk(a.getNoInduk().trim());
        a.setNama(a.getNama().trim());
        a.setKontak(a.getKontak() == null ? "" : a.getKontak().trim());
        if (!a.getNoInduk().matches("[0-9A-Za-z.-]{3,30}")) {
            throw new ValidasiException("No. induk 3-30 karakter (angka/huruf/titik/minus).");
        }
        if (!Konstanta.JENIS_SISWA.equals(a.getJenis()) && !Konstanta.JENIS_GURU.equals(a.getJenis())) {
            throw new ValidasiException("Jenis anggota harus SISWA atau GURU.");
        }
        if (!a.getKontak().isEmpty() && !a.getKontak().matches("[0-9+ -]{8,20}")) {
            throw new ValidasiException("Kontak harus nomor telepon 8-20 digit.");
        }
        if (dao.isNoIndukDipakai(a.getNoInduk(), a.getId())) {
            throw new ValidasiException("No. induk " + a.getNoInduk() + " sudah terdaftar.");
        }
        if (a.getId() == 0) {
            dao.insert(a);
            AuthService.log(logDao, Konstanta.LOG_TAMBAH, "Anggota: " + a.getNoInduk() + " " + a.getNama());
        } else {
            dao.update(a);
            AuthService.log(logDao, Konstanta.LOG_UBAH, "Anggota: " + a.getNoInduk() + " " + a.getNama());
        }
    }

    /** Aturan 7 & 8: hanya Admin, dan hanya bila belum pernah bertransaksi. */
    public void hapus(int id) throws ValidasiException, SQLException {
        AuthService.wajibAdmin();
        if (dao.isDipakai(id)) {
            throw new ValidasiException("Anggota tidak bisa dihapus karena memiliki riwayat peminjaman.");
        }
        Anggota a = dao.findById(id);
        dao.delete(id);
        AuthService.log(logDao, Konstanta.LOG_HAPUS, "Anggota: " + (a == null ? id : a.getNoInduk() + " " + a.getNama()));
    }
}

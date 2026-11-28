package service;

import dao.KategoriDao;
import dao.LogDao;
import exception.ValidasiException;
import java.sql.SQLException;
import java.util.List;
import model.KategoriBuku;
import util.FormatUtil;
import util.Konstanta;

public class KategoriService {

    private final KategoriDao dao = new KategoriDao();
    private final LogDao logDao = new LogDao();

    public List<KategoriBuku> getAll() throws SQLException {
        return dao.findAll();
    }

    public List<KategoriBuku> cari(String keyword) throws SQLException {
        return dao.cari(keyword == null ? "" : keyword.trim());
    }

    public void simpan(KategoriBuku k) throws ValidasiException, SQLException {
        AuthService.wajibAdmin();
        if (FormatUtil.kosong(k.getNamaKategori())) {
            throw new ValidasiException("Nama kategori wajib diisi.");
        }
        k.setNamaKategori(k.getNamaKategori().trim());
        if (k.getNamaKategori().length() > 100) {
            throw new ValidasiException("Nama kategori maksimal 100 karakter.");
        }
        if (dao.isNamaDipakai(k.getNamaKategori(), k.getId())) {
            throw new ValidasiException("Kategori \"" + k.getNamaKategori() + "\" sudah ada.");
        }
        if (k.getId() == 0) {
            dao.insert(k);
            AuthService.log(logDao, Konstanta.LOG_TAMBAH, "Kategori: " + k.getNamaKategori());
        } else {
            if (dao.findById(k.getId()) == null) {
                throw new ValidasiException("Data kategori sudah tidak ada.");
            }
            dao.update(k);
            AuthService.log(logDao, Konstanta.LOG_UBAH, "Kategori #" + k.getId() + ": " + k.getNamaKategori());
        }
    }

    public void hapus(int id) throws ValidasiException, SQLException {
        AuthService.wajibAdmin();
        if (dao.isDipakai(id)) {
            throw new ValidasiException("Kategori tidak bisa dihapus karena masih dipakai oleh data buku.");
        }
        KategoriBuku k = dao.findById(id);
        dao.delete(id);
        AuthService.log(logDao, Konstanta.LOG_HAPUS, "Kategori: " + (k == null ? id : k.getNamaKategori()));
    }
}

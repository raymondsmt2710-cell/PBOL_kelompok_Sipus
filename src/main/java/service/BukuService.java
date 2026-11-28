package service;

import dao.BukuDao;
import dao.KategoriDao;
import dao.LogDao;
import exception.ValidasiException;
import java.sql.SQLException;
import java.time.Year;
import java.util.List;
import model.Buku;
import util.FormatUtil;
import util.Konstanta;

public class BukuService {

    private final BukuDao dao = new BukuDao();
    private final KategoriDao kategoriDao = new KategoriDao();
    private final LogDao logDao = new LogDao();

    public List<Buku> getAll() throws SQLException {
        return dao.findAll();
    }

    public List<Buku> getTersedia() throws SQLException {
        return dao.findTersedia();
    }

    public List<Buku> cari(String keyword) throws SQLException {
        return dao.cari(keyword);
    }

    public List<Buku> cari(String keyword, int idKategori) throws SQLException {
        return dao.cari(keyword, idKategori);
    }

    public void simpan(Buku b) throws ValidasiException, SQLException {
        AuthService.wajibAdmin(); // Admin kelola, Petugas hanya lihat
        validasi(b);
        if (dao.isKodeDipakai(b.getKodeBuku(), b.getId())) {
            throw new ValidasiException("Kode buku " + b.getKodeBuku() + " sudah dipakai.");
        }
        if (b.getId() == 0) {
            dao.insert(b);
            AuthService.log(logDao, Konstanta.LOG_TAMBAH, "Buku: " + b.getKodeBuku() + " " + b.getJudul());
        } else {
            Buku lama = dao.findById(b.getId());
            if (lama == null) {
                throw new ValidasiException("Data buku sudah tidak ada.");
            }
            if (b.getStokTotal() < lama.getSedangDipinjam()) {
                throw new ValidasiException("Stok total tidak boleh kurang dari jumlah yang sedang dipinjam ("
                        + lama.getSedangDipinjam() + " eksemplar).");
            }
            dao.update(b);
            AuthService.log(logDao, Konstanta.LOG_UBAH, "Buku: " + b.getKodeBuku() + " " + b.getJudul());
        }
    }

    public void hapus(int id) throws ValidasiException, SQLException {
        AuthService.wajibAdmin();
        if (dao.isDipakai(id)) {
            throw new ValidasiException("Buku tidak bisa dihapus karena sudah tercatat di transaksi peminjaman.");
        }
        Buku b = dao.findById(id);
        dao.delete(id);
        AuthService.log(logDao, Konstanta.LOG_HAPUS, "Buku: " + (b == null ? id : b.getKodeBuku() + " " + b.getJudul()));
    }

    private void validasi(Buku b) throws ValidasiException, SQLException {
        if (FormatUtil.kosong(b.getKodeBuku()) || FormatUtil.kosong(b.getJudul())
                || FormatUtil.kosong(b.getPengarang())) {
            throw new ValidasiException("Kode, judul, dan pengarang wajib diisi.");
        }
        b.setKodeBuku(b.getKodeBuku().trim().toUpperCase());
        b.setJudul(b.getJudul().trim());
        b.setPengarang(b.getPengarang().trim());
        b.setPenerbit(b.getPenerbit() == null ? "" : b.getPenerbit().trim());
        if (!b.getKodeBuku().matches("[A-Z0-9-]{3,20}")) {
            throw new ValidasiException("Kode buku 3-20 karakter: huruf, angka, atau tanda minus.");
        }
        if (b.getIdKategori() <= 0) {
            throw new ValidasiException("Kategori wajib dipilih.");
        }
        if (kategoriDao.findById(b.getIdKategori()) == null) {
            throw new ValidasiException("Kategori yang dipilih sudah tidak ada. Muat ulang data kategori.");
        }
        int tahunIni = Year.now().getValue();
        if (b.getTahunTerbit() < Konstanta.TAHUN_TERBIT_MIN || b.getTahunTerbit() > tahunIni) {
            throw new ValidasiException("Tahun terbit harus antara " + Konstanta.TAHUN_TERBIT_MIN
                    + " dan " + tahunIni + ".");
        }
        if (b.getStokTotal() < 0 || b.getStokTotal() > Konstanta.STOK_TOTAL_MAKS) {
            throw new ValidasiException("Stok total harus 0 - " + Konstanta.STOK_TOTAL_MAKS + ".");
        }
    }
}

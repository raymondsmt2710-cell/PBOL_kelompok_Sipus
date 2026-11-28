package service;

import config.DatabaseConnection;
import dao.AnggotaDao;
import dao.BukuDao;
import dao.LogDao;
import dao.PeminjamanDao;
import exception.BukuTidakTersediaException;
import exception.ValidasiException;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import model.Anggota;
import model.DetailPeminjaman;
import model.Peminjaman;
import model.User;
import util.FormatUtil;
import util.Konstanta;

public class PeminjamanService {

    private final PeminjamanDao peminjamanDao = new PeminjamanDao();
    private final BukuDao bukuDao = new BukuDao();
    private final AnggotaDao anggotaDao = new AnggotaDao();
    private final LogDao logDao = new LogDao();

    /**
     * Menyimpan header, detail, dan pengurangan stok dalam SATU transaksi database.
     * Bila satu langkah gagal, semuanya di-rollback.
     */
    public Peminjaman simpan(Anggota anggota, List<DetailPeminjaman> keranjang, int lamaHari)
            throws ValidasiException, SQLException {
        User petugas = AuthService.wajibLogin();
        validasiAwal(anggota, keranjang, lamaHari);

        LocalDate hariIni = LocalDate.now();
        Peminjaman p = new Peminjaman(anggota.getId(), petugas.getId(), hariIni, hariIni.plusDays(lamaHari));
        p.setNamaAnggota(anggota.getNama());
        p.setNoInduk(anggota.getNoInduk());
        p.setNamaUser(petugas.getNama());

        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                // Aturan 5: masih punya denda belum lunas
                long denda = anggotaDao.totalDendaBelumLunas(c, anggota.getId());
                if (denda > 0) {
                    throw new ValidasiException(anggota.getNama() + " masih memiliki denda belum lunas sebesar "
                            + FormatUtil.rupiah(denda) + ". Lunasi dulu di menu Pengembalian.");
                }
                // Aturan 1: batas buku aktif
                int aktif = anggotaDao.hitungBukuSedangDipinjam(c, anggota.getId());
                if (aktif + keranjang.size() > Konstanta.MAX_PINJAM_AKTIF) {
                    throw new ValidasiException(anggota.getNama() + " sedang meminjam " + aktif
                            + " buku. Maksimal " + Konstanta.MAX_PINJAM_AKTIF + " buku aktif, sisa kuota "
                            + Math.max(0, Konstanta.MAX_PINJAM_AKTIF - aktif) + ".");
                }

                p.setKodePinjam(peminjamanDao.generateKode(c, hariIni));
                peminjamanDao.insertHeader(c, p);

                for (DetailPeminjaman d : keranjang) {
                    // Aturan 2 & 6: kurangi stok secara atomic
                    if (!bukuDao.kurangiStok(c, d.getIdBuku())) {
                        throw new BukuTidakTersediaException(d.getKodeBuku(), d.getJudul());
                    }
                    d.setIdPeminjaman(p.getId());
                    peminjamanDao.insertDetail(c, d);
                    p.tambahDetail(d);
                }
                c.commit();
            } catch (ValidasiException | SQLException | RuntimeException e) {
                c.rollback();
                p.setId(0);
                p.getDetail().clear();
                throw e;
            } finally {
                c.setAutoCommit(true);
            }
        }

        AuthService.log(logDao, Konstanta.LOG_PINJAM, p.getKodePinjam() + " oleh " + anggota.getNoInduk()
                + " (" + p.getDetail().size() + " buku)");
        return p;
    }

    private void validasiAwal(Anggota anggota, List<DetailPeminjaman> keranjang, int lamaHari)
            throws ValidasiException {
        if (anggota == null) {
            throw new ValidasiException("Pilih anggota terlebih dahulu.");
        }
        if (keranjang == null || keranjang.isEmpty()) {
            throw new ValidasiException("Keranjang pinjam masih kosong.");
        }
        if (keranjang.size() > Konstanta.MAX_PINJAM_AKTIF) {
            throw new ValidasiException("Maksimal " + Konstanta.MAX_PINJAM_AKTIF + " buku per anggota.");
        }
        // Aturan 3
        if (lamaHari < 1 || lamaHari > Konstanta.MAX_HARI_PINJAM) {
            throw new ValidasiException("Lama pinjam 1 - " + Konstanta.MAX_HARI_PINJAM + " hari.");
        }
        Set<Integer> unik = new HashSet<>();
        for (DetailPeminjaman d : keranjang) {
            if (!unik.add(d.getIdBuku())) {
                throw new ValidasiException("Buku \"" + d.getJudul() + "\" ada lebih dari satu di keranjang.");
            }
        }
    }
}

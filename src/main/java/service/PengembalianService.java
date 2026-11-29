
package service;

import config.DatabaseConnection;
import dao.BukuDao;
import dao.LogDao;
import dao.PeminjamanDao;
import dao.PengembalianDao;
import exception.ValidasiException;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import model.DetailPeminjaman;
import model.Pengembalian;
import model.Peminjaman;
import model.User;
import util.FormatUtil;
import util.Konstanta;

public class PengembalianService {

    private final PengembalianDao pengembalianDao = new PengembalianDao();
    private final PeminjamanDao peminjamanDao = new PeminjamanDao();
    private final BukuDao bukuDao = new BukuDao();
    private final LogDao logDao = new LogDao();

    public List<Peminjaman> getPeminjamanAktif() throws SQLException {
        return peminjamanDao.findAktif();
    }

    public List<DetailPeminjaman> getDetail(int idPeminjaman)
            throws SQLException {
        return peminjamanDao.findDetail(idPeminjaman);
    }

    public List<Pengembalian> getDendaBelumLunas()
            throws SQLException {
        return pengembalianDao.findBelumLunas();
    }

    public List<Pengembalian> getRiwayat()
            throws SQLException {
        return pengembalianDao.findRiwayat();
    }

    public Pengembalian kembalikan(
            int idPeminjaman,
            List<DetailPeminjaman> dipilih,
            String catatanKondisi)
            throws ValidasiException, SQLException {

        User petugas = AuthService.wajibLogin();

        if (dipilih == null || dipilih.isEmpty()) {
            throw new ValidasiException("Pilih minimal satu buku yang dikembalikan.");
        }

        Set<Integer> idTerpilih = new HashSet<>();
        for (DetailPeminjaman d : dipilih) {
            if (d == null || d.getId() <= 0
                    || !idTerpilih.add(d.getId())) {
                throw new ValidasiException("Daftar buku tidak valid atau terdapat pilihan ganda.");
            }
        }

        Pengembalian hasil;

        try (Connection c = DatabaseConnection.getConnection()) {
            boolean autoCommitAwal = c.getAutoCommit();
            c.setAutoCommit(false);

            try {
                String status = peminjamanDao.lockStatus(c, idPeminjaman);

                if (!Konstanta.STATUS_DIPINJAM.equals(status)) {
                    throw new ValidasiException(
                            "Peminjaman tidak ditemukan atau sudah selesai.");
                }

                LocalDate tglRencana = ambilTanggalRencana(c, idPeminjaman);

                List<DetailPeminjaman> semuaDetail =
                        peminjamanDao.findDetail(c, idPeminjaman);

                Set<Integer> detailAktif = new HashSet<>();
                for (DetailPeminjaman d : semuaDetail) {
                    if (d.isDipinjam()) {
                        detailAktif.add(d.getId());
                    }
                }

                if (!detailAktif.containsAll(idTerpilih)) {
                    throw new ValidasiException(
                            "Ada buku yang bukan bagian dari peminjaman aktif atau sudah dikembalikan.");
                }

                LocalDate hariIni = LocalDate.now();

                hasil = new Pengembalian(
                        idPeminjaman,
                        petugas.getId(),
                        tglRencana,
                        hariIni,
                        dipilih.size(),
                        FormatUtil.kosong(catatanKondisi)
                                ? null : catatanKondisi.trim()
                );

                hasil.setStatusDenda(
                        hasil.getDenda() > 0
                                ? Konstanta.DENDA_BELUM_LUNAS
                                : Konstanta.DENDA_TIDAK_ADA
                );

                int idPengembalian = pengembalianDao.insert(c, hasil);

                for (DetailPeminjaman d : dipilih) {
                    boolean berhasil = peminjamanDao.tandaiKembali(
                            c, d.getId(), idPengembalian, hariIni);

                    if (!berhasil) {
                        throw new ValidasiException(
                                "Buku " + d.getKodeBuku()
                                        + " sudah dikembalikan oleh proses lain.");
                    }

                    bukuDao.tambahStok(c, d.getIdBuku());
                }

                int sisa = peminjamanDao.hitungDetailAktif(c, idPeminjaman);

                if (sisa == 0) {
                    peminjamanDao.updateStatus(
                            c, idPeminjaman,
                            Konstanta.STATUS_DIKEMBALIKAN);
                }

                c.commit();

            } catch (ValidasiException | SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(autoCommitAwal);
            }
        }

        AuthService.log(
                logDao,
                Konstanta.LOG_KEMBALI,
                "Pengembalian " + hasil.getJumlahBuku()
                        + " buku dari peminjaman ID " + idPeminjaman
                        + ", denda " + FormatUtil.rupiah(hasil.getDenda())
        );

        return hasil;
    }

    public void lunasiDenda(int idPengembalian)
            throws ValidasiException, SQLException {

        AuthService.wajibLogin();

        try (Connection c = DatabaseConnection.getConnection()) {
            boolean autoCommitAwal = c.getAutoCommit();
            c.setAutoCommit(false);

            try {
                Pengembalian p =
                        pengembalianDao.lockById(c, idPengembalian);

                if (p == null) {
                    throw new ValidasiException("Data pengembalian tidak ditemukan.");
                }

                if (!Konstanta.DENDA_BELUM_LUNAS.equals(p.getStatusDenda())) {
                    throw new ValidasiException("Denda ini tidak berstatus belum lunas.");
                }

                if (!pengembalianDao.lunasiDenda(c, idPengembalian)) {
                    throw new ValidasiException("Gagal memperbarui status pembayaran denda.");
                }

                c.commit();

            } catch (ValidasiException | SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(autoCommitAwal);
            }
        }

        AuthService.log(
                logDao,
                Konstanta.LOG_BAYAR,
                "Pelunasan denda pengembalian ID " + idPengembalian
        );
    }

    private LocalDate ambilTanggalRencana(Connection c, int idPeminjaman)
            throws SQLException, ValidasiException {

        String sql = "SELECT tgl_rencana_kembali "
                + "FROM peminjaman WHERE id = ?";

        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idPeminjaman);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new ValidasiException("Peminjaman tidak ditemukan.");
                }

                Date tanggal = rs.getDate("tgl_rencana_kembali");
                return tanggal.toLocalDate();
            }
        }
    }
}
